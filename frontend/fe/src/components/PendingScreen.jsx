import React, { useState, useEffect } from "react";
import { fakeApi } from "../middleware/AuthConstants";

function PendingScreen({ me, onApproved }) {
  const [checking, setChecking] = useState(false);

  useEffect(() => {
    const id = setInterval(async () => {
      setChecking(true);
      try {
        const user = await fakeApi.login({ email: me.email, password: me._loginPassword });
        if (user.status === "active") { clearInterval(id); onApproved(user); }
      } catch { /* ignore */ }
      finally { setChecking(false); }
    }, 5000);
    return () => clearInterval(id);
  }, [me, onApproved]);

  return (
    <div className="card card--sm" style={{ textAlign: "center" }}>
      <div className="spinner" />
      <p style={{ fontSize: 18, fontWeight: 700, margin: 0 }}>승인 대기 중입니다...</p>
      <p className="text-muted" style={{ marginTop: 4 }}>본사에서 승인되면 자동으로 로그인됩니다.</p>
      {checking && <p className="text-muted" style={{ marginTop: 8, fontSize: 12 }}>승인 여부 확인 중...</p>}
    </div>
  );
}

export default PendingScreen;
