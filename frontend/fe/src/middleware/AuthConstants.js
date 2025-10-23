const PARTNER_CODE = "HQ-2025-OK"; // 협력사 가입 시 요구되는 본사 인증 코드(데모)
const STORAGE_KEY = "users"; // localStorage 키

const normEmail = (e) => (e || "").trim().toLowerCase();
const readUsers = () => {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) || "[]");
  } catch {
    return [];
  }
};
const writeUsers = (arr) => localStorage.setItem(STORAGE_KEY, JSON.stringify(arr));

/** 데모용 Fake API **/
const fakeApi = {

  /** 회원가입 */
  async register(user) {
    const users = readUsers();
    const email = normEmail(user.email);
    if (users.some((u) => normEmail(u.email) === email)) {
      throw new Error("이미 존재하는 이메일입니다.");
    }

    // 파트너: 코드 검증 + pending, 본사: active
    if (user.type === "partner") {
      if (!user.hqCode || user.hqCode.trim() !== PARTNER_CODE) {
        throw new Error("본사 인증 코드가 올바르지 않습니다.");
      }
      user.status = "pending";
    } else {
      user.status = "active";
    }

    const toSave = { ...user };
    delete toSave.hqCode; // 인증 코드는 저장하지 않음
    toSave.email = email; // 표준화 저장

    users.push(toSave);
    writeUsers(users);
    return { ok: true, user: toSave };
  },

  /** 로그인 (객체/개별 인자 모두 지원) **/
  async login(arg1, arg2) {
    let email, password;
    if (typeof arg1 === "object") {
      email = arg1.email;
      password = arg1.password;
    } else {
      email = arg1;
      password = arg2;
    }
    const users = readUsers();
    const u = users.find((x) => normEmail(x.email) === normEmail(email));
    if (!u || u.password !== password) throw new Error("이메일 또는 비밀번호가 올바르지 않습니다.");
    return u; // pending이어도 반환 → UI에서 처리
  },

  /** 승인 대기 목록(파트너) **/
  async listApprovals() {
    const users = readUsers();
    return users.filter((u) => u.type === "partner" && u.status === "pending");
  },

  /** 승인 처리 **/
  async approve(email) {
    const users = readUsers();
    const idx = users.findIndex((u) => normEmail(u.email) === normEmail(email));
    if (idx === -1) throw new Error("사용자를 찾을 수 없습니다.");
    users[idx].status = "active";
    writeUsers(users);
    return { ok: true };
  },
};

export { PARTNER_CODE, STORAGE_KEY, normEmail, readUsers, writeUsers, fakeApi };
