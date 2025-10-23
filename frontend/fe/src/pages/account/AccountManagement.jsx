import React, { useEffect, useState, useRef } from "react";
import '../../css/AccountManagement.css';

import { userApi } from '../../services/userApi'
import { codeApi } from '../../services/codeApi'

const STORAGE_KEY = "esg_supplier_companies_v1";

function loadCompanies() {
  const raw = localStorage.getItem(STORAGE_KEY);
  return raw | JSON.parse(raw);
}

const AccountManagement = () => {

  const [isEdit, setIsEdit] = useState(false);
  const [industryList, setIndustryList] = useState([]);
  // const [confirmPw, setConfirmPw] = useState("");
  const [initialForm, setInitialForm] = useState(null);

  const [toast, setToast] = useState("");

  const [form, setForm] = useState({
    companyId: "",
    companyName: "",
    department: "",
    phone: "",
    email: "",
    // companyPw: "",
    companyTier: "",
    companyCategory: "",
    parentId: "",
    companyCode: "",
  });

  useEffect(() => {
    const fetchInitialData = async () => {
      try {
        const [industryResponse, myInfoResponse] = await Promise.all([
          codeApi.getCodesByGroup("INDUSTRY"),
          userApi.getMyInfo()
        ]);

        setIndustryList(industryResponse.data);
        const myData = myInfoResponse.data;

        const tierResponse = myData.tierCdId
          ? await codeApi.getCodeById({ "id": myData.tierCdId })
          : null;
        
        const tierName = tierResponse?.data?.cdName || '';

        const initialData = {
          companyId: myData.id || "",
          companyName: myData.name || "",
          department: myData.department || "",
          phone: myData.phone || "",
          email: myData.email || "",
          companyTier: tierName,
          companyCategory: myData.categoryCdId || "",
          parentId: myData.parentId || "",
          companyCode: myData.companyCode || "",
        };

        console.log(initialData);
        setForm(initialData);
        setInitialForm(initialData);
      } catch (error) {
        console.error("데이터를 불러오는 데 실패했습니다.", error);
      }
    };
    
    fetchInitialData();
  }, []);


  function onChange(e) {setForm({ ...form, [e.target.name]: e.target.value }); }
  // function onChangeConfirmPw(e) {setConfirmPw(e.target.value);}

  const callMyData = () => {
    userApi.getMyInfo()
      .then(response1 => {
        console.log(response1.data);
        setForm({
          companyId: response1.data.id,
          companyName: response1.data.name,
          department: response1.data.department,
          phone: response1.data.phone,
          email: response1.data.email,
          // companyPw: response1.data.companyPw,
          // companyTier: response1.data.tierCdId,
          companyCategory: response1.data.categoryCdId,
          parentId: response1.data.parentId,
          companyCode: response1.data.companyCode,
        })

        // companyTier
        codeApi.getCodeById({"id" : response1.data.tierCdId})
          .then(response2 => {
            setForm(prevForm => ({...prevForm, companyTier: `${response2.data.cdCode}: ${response2.data.cdName}`}))
          })
          .catch(error2 => {
              console.error("회사 단계 데이터를 불러오는 데 실패했습니다.", error2);
          });
      })
      .catch(error1 => {
          console.error("회사 정보를 불러오는 데 실패했습니다.", error1);
      });
  };

  const handleCancelEdit = () => {
    setForm(initialForm); // initialForm으로 상태 복원
    setIsEdit(false);
  };

  const handleSaveData = async () => {
    try {
      const selectedIndustry = industryList.find(i => i.cdId === form.companyCategory);
      if (!selectedIndustry) {
        console.error("선택된 산업군 코드를 찾을 수 없습니다.");
        return;
      }

      const userData = {
        companyName: form.companyName,
        department: form.department,
        phone: form.phone,
        email: form.email,
        companyCategory: selectedIndustry.cdId,
      };

      await userApi.updateUserInfo(form.companyId, userData);
      
      setForm(prevForm => ({
        ...prevForm,
        companyName: userData.name,
        department: userData.department,
        phone: userData.phone,
        email: userData.email,
        companyCategory: userData.categoryCdId
      }));

      setInitialForm(prevInitial => ({
        ...prevInitial,
        companyName: userData.name,
        department: userData.department,
        phone: userData.phone,
        email: userData.email,
        companyCategory: userData.categoryCdId
      }));

      setIsEdit(false);
      alert("정보가 성공적으로 저장되었습니다.");
    } catch (error) {
      console.error("정보 저장 실패:", error);
      alert("정보 저장에 실패했습니다.");
    }
  };

  function pingToast(msg) {
    setToast(msg);
    setTimeout(()=>setToast(""), 1600);
  }

  return (
    <div className="content">
      <div className="page-title">계정 관리</div>
      <div className="account-management-container">
        <div className="header-row">
          <div className="form-row">
            <label>회사명</label>
            <input type="text" name="companyName" value={form?.companyName} onChange={onChange} disabled={!isEdit} />
          </div>
          { isEdit ? 
            <>
              <button className="account-btn primary" onClick={handleSaveData}>저장</button>
              <button className="account-btn" onClick={handleCancelEdit}>취소</button>
            </>

            :
            <button className="account-btn" onClick={()=>{
              setIsEdit(true);
            }}>수정</button>
          }
        </div>
        <div className="form-section">
          <div className="form-row">
            <label>단계</label>
            <input type="text" name="companyTier" value={form?.companyTier} disabled />
          </div>
          <div className="form-row">
            <label>산업군</label>
            <select name="companyCategory" value={form?.companyCategory} onChange={onChange} disabled={!isEdit} >
              {industryList.map((catObj) => (<option key={catObj.cdId} value={catObj.cdId}>{`${catObj.cdCode}: ${catObj.cdName}`}</option>))}
            </select>
          </div>
          <div className="form-row">
            <label>담당 부서</label>
            <input type="text" name="department" value={form?.department} onChange={onChange} disabled={!isEdit} />
          </div>
          <div className="form-row">
            <label>연락처</label>
            <input type="text" name="phone" value={form?.phone} onChange={onChange} disabled={!isEdit} />
          </div>
          <div className="form-row">
            <label>이메일</label>
            <input type="email" name="email"  value={form?.email} onChange={onChange} disabled />
          </div>
          {/* <div className="form-row">
            <label>비밀번호</label>
            <input type="password" name="companyPw" value={form?.companyPw} onChange={onChange} disabled={!isEdit} />
          </div> */}
          {/* {isEdit && 
            <div className="form-row">
              <label>비밀번호 확인</label>
              <input type="password" name="confirmPw" value={confirmPw} onChange={onChangeConfirmPw} disabled={!isEdit} />
            </div>
          } */}
          {/* {form?.companyTier?
            <div className="form-row">
              <label>본사 인증 코드</label>
              <input type="password" name="companyCode" value="authcode" disabled={isEdit?"":"disabled"} />
            </div>
            :
            <div></div>
          } */}
          
        </div>
        {toast && <div className="toast">{toast}</div>}
      </div>
    </div>
  );
};

export default AccountManagement;
