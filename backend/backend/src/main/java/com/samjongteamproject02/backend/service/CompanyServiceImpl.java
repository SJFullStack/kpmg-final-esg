package com.samjongteamproject02.backend.service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.samjongteamproject02.backend.config.security.JwtTokenProvider;
import com.samjongteamproject02.backend.config.security.SecurityUtil;
import com.samjongteamproject02.backend.domain.Code.CodeGroup;
import com.samjongteamproject02.backend.domain.Company;
import com.samjongteamproject02.backend.dto.auth.response.TokenResponse;
import com.samjongteamproject02.backend.dto.company.mapper.CompanyMapper;
import com.samjongteamproject02.backend.dto.company.request.CompanyMyDataRequest;
import com.samjongteamproject02.backend.dto.company.request.CompanySigninRequest;
import com.samjongteamproject02.backend.dto.company.request.CompanySignupRequest;
import com.samjongteamproject02.backend.dto.company.response.CompanyResponse;
import com.samjongteamproject02.backend.repository.CodeRepository;
import com.samjongteamproject02.backend.repository.CompanyRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

/**
 * 핵심 변경 요약
 * 1) 자회사 가입(requestAffiliateSignup): tier_cd_id를 받지 않고 "미정(UNASSIGNED)" 코드로 저장
 * 2) 승인(approveChild): 요청으로 받은 tierCdId를 최종 확정하여 저장 + 상태 APPROVED
 * 3) 모회사 가입(signup): 항상 모회사(HQ)로 강제 설정
 * 4) 일반 수정(update): 티어는 변경하지 않음(승인 API로만 변경)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanyServiceImpl implements CompanyService {

    private final JwtTokenProvider jwtTokenProvider;
    private final CompanyRepository companyRepository;
    private final CompanyMapper companyMapper;
    private final CodeRepository codeRepository;
    private final SecurityUtil securityUtil;
    private final PasswordEncoder passwordEncoder;

    // 난수 생성 유틸 (숫자만 8자리)
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static String randomNumeric8() {
        StringBuilder sb = new StringBuilder(8);
        for (int i = 0; i < 8; i++) sb.append(SECURE_RANDOM.nextInt(10));
        return sb.toString();
    }

    @Value("${jwt.access-token-validity-ms:3600000}")
    private long accessValidity;

    // STATUS (cd_group='STATUS')의 cd_code
    private static final int STATUS_PENDING_CODE   = 401; // 승인대기
    private static final int STATUS_APPROVED_CODE  = 402; // 승인완료
    private static final int STATUS_REJECTED_CODE  = 403; // 반려

    // COMPANY_TIER (cd_group='COMPANY_TIER')의 cd_code
    private static final int TIER_HEAD_OFFICE_CODE = 101; // 1차사(HQ)
    private static final int TIER_SECOND_PARTY_CODE  = 102; // 2차사
    private static final int TIER_THIRD_PARTY_CODE = 103; // 3차사
    private static final int TIER_UNASSIGNED_CODE    = 199; // 미정 (가입 대기)

    // ✅ 그룹 Enum 상수 (문자열 금지)
    private static final CodeGroup G_STATUS   = CodeGroup.STATUS;
    private static final CodeGroup G_TIER     = CodeGroup.COMPANY_TIER;
    private static final CodeGroup G_INDUSTRY = CodeGroup.INDUSTRY;
    private static final CodeGroup GROUP_METRIC   = CodeGroup.METRIC;   // 👈 추가

    /** 특정 그룹/코드로 code.cd_id 조회(없으면 400 에러) */
    private int getCodeId(CodeGroup group, int code) {
        return codeRepository.findByGroupAndCode(group, code)
                .map(c -> c.getId().intValue()) // Code.id: Integer → int
                .orElseThrow(() ->
                        new IllegalArgumentException("코드가 존재하지 않습니다. group=" + group + ", code=" + code));
    }

    /** 모회사 여부 검사 (해당 company가 COMPANY_TIER/101 인지) */
    private boolean isHeadOffice(Company c) {
        return codeRepository.findById(c.getTierCdId())
                .map(cd -> cd.getGroup() == CodeGroup.COMPANY_TIER && cd.getCode() == TIER_HEAD_OFFICE_CODE)
                .orElse(false);
    }

    /** aprv_cd 로 모회사 로드 + 모회사 검증 */
    private Company loadHqByKeyOrThrow(String hqKey) {
        Company hq = companyRepository.findByAprvCd(hqKey)
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 본사키입니다."));
        if (!isHeadOffice(hq)) throw new IllegalArgumentException("본사키는 모회사에만 발급됩니다.");
        return hq;
    }

    // ---------------- 가입 ----------------

    /**
     * 모회사 가입 (/signup/hq 용)
     * - 항상 HQ 티어로 강제
     * - 즉시 APPROVED + aprv_cd 발급
     * - 비번은 반드시 해시 저장
     */
    @Override
    @Transactional
    public CompanyResponse signup(CompanySignupRequest request) {
        if (companyRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("이미 등록된 이메일입니다.");
        }

        int statusApprovedId = getCodeId(G_STATUS, STATUS_APPROVED_CODE);
        int hqTierId         = getCodeId(G_TIER,   TIER_HEAD_OFFICE_CODE);

        Company company = Company.builder()
                .name(request.getCompanyName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getCompanyPw())) // 🔐 해시 저장
                .companyCode(request.getCompanyCode())
                .tierCdId(hqTierId) // ✅ HQ 고정
                .categoryCdId(Integer.parseInt(request.getCompanyCategory()))
                .department(request.getDepartment())
                .phone(request.getPhone())
                .stateCdId(statusApprovedId) // 즉시 활성
                .parentId(null) // 최상위
                .build();

        // 본사키 생성(16자)
        String headOfficeKey = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        company.setAprvCd(headOfficeKey);

        companyRepository.save(company);
        return companyMapper.toResponse(company);
    }

    /**
     * 자회사 가입요청 (/signup/child 용)
     * - 티어는 입력받지 않음
     * - tier_cd_id = UNASSIGNED(미정) 으로 저장(스키마 NOT NULL 유지)
     * - 상태는 PENDING, parent_id는 본사 id
     */
    @Override
    @Transactional
    public CompanyResponse requestAffiliateSignup(CompanySignupRequest request, String hqKey) {
        if (companyRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("이미 등록된 이메일입니다.");
        }

        Company head = loadHqByKeyOrThrow(hqKey);

        int statusPendingId   = getCodeId(G_STATUS, STATUS_PENDING_CODE);
        int unassignedTierId  = getCodeId(G_TIER,TIER_UNASSIGNED_CODE);
        int categoryCdId      = Integer.parseInt(request.getCompanyCategory());

        Company affiliate = Company.builder()
                .name(request.getCompanyName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getCompanyPw())) // 🔐 해시 저장
                .companyCode(request.getCompanyCode())
                .tierCdId(unassignedTierId) // ✅ 미정으로 저장(스키마 NOT NULL 대응)
                .categoryCdId(categoryCdId)
                .department(request.getDepartment())
                .phone(request.getPhone())
                .stateCdId(statusPendingId) // 승인대기
                .parentId(head.getId())     // 모회사 연결
                .build();

        companyRepository.save(affiliate);
        return companyMapper.toResponse(affiliate);
    }

    // ---------------- 로그인 ----------------

    @Override
    @Transactional(readOnly = true)
    public TokenResponse signin(CompanySigninRequest request) {
        Company company = companyRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new EntityNotFoundException("등록되지 않은 회사입니다."));

        String raw = request.getCompanyPw();
        String stored = company.getPassword();

        // 정상 해시 매칭
        if (!passwordEncoder.matches(raw, stored)) {
            // (과거 평문 저장 케이스 지원) 평문과 같으면 해시로 승격
            boolean looksHashed = stored != null && stored.startsWith("$2");
            if (!looksHashed && raw.equals(stored)) {
                company.setPassword(passwordEncoder.encode(raw));
                companyRepository.save(company);
            } else {
                throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
            }
        }

        int statusApprovedId = getCodeId(G_STATUS, STATUS_APPROVED_CODE);
        if (company.getStateCdId() != statusApprovedId) {
            throw new IllegalStateException("승인 대기/반려 상태는 로그인할 수 없습니다.");
        }

        String access  = jwtTokenProvider.createAccessToken(company.getId(), company.getEmail());
        String refresh = jwtTokenProvider.createRefreshToken(company.getId(), company.getEmail());

        return TokenResponse.builder()
                .accessToken(access)
                .refreshToken(refresh)
                .tokenType("Bearer")
                .expiresIn(accessValidity)
                .build();
    }

    // ---------------- 관리자(모회사) 전용 ----------------

    @Override
    @Transactional(readOnly = true)
    public List<CompanyResponse> listPendingChildren(String hqKey) {
        Company head = loadHqByKeyOrThrow(hqKey);
        int statusPendingId = getCodeId(G_STATUS, STATUS_PENDING_CODE);
        return companyRepository.findAllByParentIdAndStateCdId(head.getId(), statusPendingId)
                .stream().map(companyMapper::toResponse).toList();
    }

    /**
     * 승인 시: tierCdId를 반드시 입력받아 최종 확정
     * - child가 이 본사의 자회사인지 검증
     * - tierCdId가 COMPANY_TIER 그룹의 유효한 cd_id인지 검증(가벼운 방어코드)
     * - 상태를 APPROVED로 변경
     */
    @Override
    @Transactional
    public CompanyResponse approveChild(Integer childId, Integer tierCdId) { 

        Company child = companyRepository.findById(childId)
                .orElseThrow(() -> new EntityNotFoundException("대상 회사를 찾을 수 없습니다."));

        // tierCdId 유효성(해당 cd_id가 COMPANY_TIER 그룹인지 확인)
        codeRepository.findById(Integer.valueOf(tierCdId)).ifPresentOrElse(cd -> {
            if (cd.getGroup() != CodeGroup.COMPANY_TIER) {
                throw new IllegalArgumentException("tierCdId가 COMPANY_TIER 그룹이 아닙니다.");
            }
        }, () -> { throw new IllegalArgumentException("유효하지 않은 tierCdId입니다."); });

        int statusApprovedId = getCodeId(G_STATUS, STATUS_APPROVED_CODE);

        child.setTierCdId(tierCdId);      // ✅ 최종 티어 확정
        child.setStateCdId(statusApprovedId);
        companyRepository.save(child);

        return companyMapper.toResponse(child);
    }

    @Override
    @Transactional
    public CompanyResponse rejectChild(Integer childId) {
        Company child = companyRepository.findById(childId)
                .orElseThrow(() -> new EntityNotFoundException("대상 회사를 찾을 수 없습니다."));
        int statusRejectedId = getCodeId(G_STATUS, STATUS_REJECTED_CODE);
        child.setStateCdId(statusRejectedId);
        // 필요 시 Company 엔티티에 reject_reason 추가하여 reason 저장
        companyRepository.save(child);
        return companyMapper.toResponse(child);
    }

    @Override
    @Transactional
    public String rotateHqKey(String hqKey) {
        Company head = loadHqByKeyOrThrow(hqKey);

        // 중복 방지: 존재하면 재시도 (확률은 매우 낮지만 안전하게)
        String newKey;
        int tries = 0;
        do {
            newKey = randomNumeric8();
            tries++;
            if (tries > 10) throw new IllegalStateException("본사 키 생성 실패(충돌 과다)");
        } while (companyRepository.existsByAprvCd(newKey));

        head.setAprvCd(newKey);
        companyRepository.save(head);
        return newKey;
    }

    // ---------------- 수정/삭제 ----------------

    /**
     * 일반 수정에서는 티어를 변경하지 않는다(승인 API에서만 변경).
     */
    @Override
    @Transactional
    public CompanyResponse update(Integer companyId, CompanyMyDataRequest request) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new EntityNotFoundException("회사 정보를 찾을 수 없습니다."));

        company.setName(request.getCompanyName());


        // ❌ 티어 변경 금지(approveChild에서만)
        company.setCategoryCdId(Integer.parseInt(request.getCompanyCategory()));
        company.setDepartment(request.getDepartment());
        company.setPhone(request.getPhone());

        companyRepository.save(company);
        return companyMapper.toResponse(company);
    }

    @Override
    @Transactional
    public void delete(Integer companyId) {
        companyRepository.deleteById(companyId);
    }

    // ---------------- 현재 로그인 회사(토큰 기준) 조회 ----------------

    @Override
    public CompanyResponse getMyCompany() {
        Integer myCompanyId = securityUtil.requireCompanyId();
        Company me = companyRepository.findById(myCompanyId)
                .orElseThrow(() -> new IllegalStateException("회사 정보를 찾을 수 없습니다. id=" + myCompanyId));
        return companyMapper.toResponse(me);
    }

    @Override
    public List<CompanyResponse> listVisibleCompanies() {
        Integer myCompanyId = securityUtil.requireCompanyId();

        Company me = companyRepository.findById(myCompanyId)
                .orElseThrow(() -> new IllegalStateException("회사 정보를 찾을 수 없습니다. id=" + myCompanyId));

        boolean isHeadquarter = (me.getParentId() == null); // parent_id가 null이면 모회사로 간주

        List<CompanyResponse> result = new ArrayList<>();

        // 1) 항상 내 회사가 맨 위
        result.add(companyMapper.toResponse(me));

        if (isHeadquarter) {
            // ✅ 모회사인 경우: 내 직속 자회사들만, 가입일(desc)
            companyRepository.findAllByParentIdOrderByCreatedAtDesc(myCompanyId).stream()
                    .map(companyMapper::toResponse)
                    .forEach(result::add);
        } else {
            // 2차/3차이면 내 회사만
            result.add(companyMapper.toResponse(me));
        }

        return result;
    }
}
