import React, { useState, useRef, useEffect } from 'react';
import PendingCompanyTable from "../components/PendingTable";
import '../css/UploadFile.css';

const UploadFile = () => {
  const [selectedFile, setSelectedFile] = useState(null);
  const fileInputRef = useRef(null);

  const [fileType, setFileType] = useState(null);

  const [sortKey, setSortKey] = useState("파일명");       // 파일명|파일유형|회사명
  const [q, setQ] = useState("");


  const fileUpload = async () => {
    console.log(`fileUpload`);

    const formdata = new FormData();
    formdata.append("file", selectedFile);

    try {
      const response = await fetch('api/upload', {
        method: 'POST',
        body: formdata,
      });

      if(response.ok) {
        const result = await response.json();
        console.log(result);
      }else{
        console.error(response.status, response.statusText);
      }
    } catch(error) {
      console.error(error);
    }
  };

  const handleFileDragOver = (event) => {
    event.preventDefault();
  };

  const handleFileDrop = (event) => {
    event.preventDefault();
    const files = event.dataTransfer.files;
    if (files.length > 0) {
      handleFiles(files);
    }
  };

  const handleFileInputChange = (event) => {
    const files = event.target.files;
    if (files.length > 0) {
      handleFiles(files);
    }
  };

  const handleFiles = (files) => {
    const file = files[0];
    const allowedTypes = [
      'text/csv',
      'application/vnd.ms-excel',
      'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    ];

    if (file && allowedTypes.includes(file.type)) {
      setSelectedFile(file);
      console.log(file)
      // alert(`File selected: ${file.name}`);
      // Here you would typically upload the file to a server
    } else {
      alert('CSV or XLSX 형식의 파일만 지원합니다.');
      setSelectedFile(null);
    }
  };

  const handleFileUploadBoxClick = () => {
    fileInputRef.current.click();
  };

  const handleDeleteFile = () => {

  }

  const handleDownloadFile = () => {

  }

  return (
    <div className="content">
      <div className="page-title">데이터 업로드</div>
        
        <div className={`upload-section ${selectedFile?"file-selected":""}`} >
          <div className='upload-div' onDragOver={handleFileDragOver}
                onDrop={handleFileDrop}
                onClick={handleFileUploadBoxClick}>
            <input type="file" ref={fileInputRef} onChange={handleFileInputChange}
              accept=".csv, application/vnd.openxmlformats-officedocument.spreadsheetml.sheet, application/vnd.ms-excel"/>
            {selectedFile?
              <>
                <p>{`${selectedFile?.name}  (size: ${(selectedFile.size/1024).toFixed(2)}KB)`}</p>
              </>
            :
              <>
                <span className="upload-icon">⬆</span>
                <span className='upload-info-text'>새로운 데이터를 업로드하여 ESG 데이터 관리를 시작해 보세요!</span>
                <span className='upload-info-text'>CSV 또는 엑셀 파일을 드래그 앤 드롭 또는 클릭하여 업로드하세요</span>
              </>
            }
          </div>
          {selectedFile?
              // <div className="form-row">
              //   <select required className="file-select" value={fileType || ""} onChange={e=>setFileType(e.target.value)}>
              //     <option value="" selected disabled hidden>파일 유형 선택</option>
              //     <option value="gas-emissions">온실가스배출량</option>
              //     <option value="etc">기타</option>
              //   </select>
              // </div>
              <button className="upload-btn" onClick={fileUpload}>업로드</button>
            : <></> }
        </div>
      
      <div className="pending-company-table">
      <div className="section-header">
        <h4>업로드 파일 목록</h4>
        {/* <span className="more-link">more...</span> */}
      </div>
      <div className="searchbar">
        <select className="search-select" value={sortKey} onChange={e=>setSortKey(e.target.value)}>
          <option>파일명</option>
          <option>회사명</option>
        </select>
        <input className="search-input" placeholder="검색" value={q} onChange={e=>setQ(e.target.value)} />
      </div>
      <PendingCompanyTable
        headers={[{name:'', width: '5%'}, {name:'파일명', width: '25%'}, {name:'파일크기', width: '10%'}, {name:'회사명', width: '25%'}, {name:'단계', width: '20%'}, {name:'action', width: '35%'}]}
        data={[
          ['9', '2024_이산화탄소배출량.csv', '29.05 KB', '자회사 B', '2차'],
          ['8', '2024_이산화탄소배출량.csv', '21.00 KB', '협력사 D', '3차'],
          ['7', '2024_이산화탄소배출량.csv', '15.76 KB', '협력사 E', '3차'],
          ['6', '2024_이산화탄소배출량.csv', '11.93 KB', '자회사 C', '2차'],
        ]}
        onDelete={handleDeleteFile}
        onDownload={handleDownloadFile}
        actionBtn={['다운로드', '삭제']}
      />
    </div>
    </div>
  );
};

export default UploadFile;
