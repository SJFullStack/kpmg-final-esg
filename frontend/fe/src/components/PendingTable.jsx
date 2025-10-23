import React, { useEffect } from 'react';

import '../css/PendingTable.css'

const PendingTable = ({ headers, data, onDelete, onDownload, actionBtn }) => {
  const buttonList = actionBtn;

  useEffect(() => {
    
  })

  const handleDeleteFile = (rowIndex) => {
    const fileId = data[rowIndex][0];
    console.log(fileId);
  }

  const handleDownloadFile = (rowIndex) => {

  }

  return (
    <div className="pending-table">
      <table>
        <thead>
          <tr>
            {headers.map((header, index) => (
              <th key={index} style={{ width: header.width }}>{header.name}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {data.map((row, rowIndex) => (
            <tr key={rowIndex}>
              {row.map((cell, cellIndex) => (
                <td key={cellIndex}>{cell}</td>
              ))}
              {actionBtn ? 
                <td className="action-button" key="action">
                  <button className="table-btn" onClick={() => handleDownloadFile(rowIndex)}>다운로드</button>
                  <button className="table-btn danger" onClick={() => handleDeleteFile(rowIndex)}>삭제</button>
                </td> 
                : <></>}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default PendingTable;
