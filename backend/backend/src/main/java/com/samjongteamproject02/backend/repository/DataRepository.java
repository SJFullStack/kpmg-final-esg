package com.samjongteamproject02.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.samjongteamproject02.backend.domain.Data;

public interface DataRepository extends JpaRepository<Data, Long> {

    // 특정 회사(companyId), 연도 범위(from~to), 특정 지표 코드(typeCodes)에 해당하는 데이터 조회
    List<Data> findByFile_Company_IdAndYearBetweenAndTypeCodeIn(
            Integer companyId, int from, int to, List<Integer> typeCodes);

    // 특정 회사(companyId), 연도 범위(from~to)에 해당하는 모든 데이터 조회
    List<Data> findByFile_Company_IdAndYearBetween(
            Integer companyId, int from, int to);

    // 특정 회사(companyId), 특정 연도(year)에 해당하는 모든 데이터 조회
    List<Data> findByFile_Company_IdAndYear(Integer companyId, int year);

    // 특정 회사(companyId), 특정 지표 코드(typeCodes)에 해당하는 데이터 조회
    List<Data> findByFile_Company_IdAndTypeCodeIn(
            Integer companyId, List<Integer> typeCodes);

    // 특정 회사(companyId)에 해당하는 모든 데이터 조회
    List<Data> findByFile_Company_Id(Integer companyId);
}
