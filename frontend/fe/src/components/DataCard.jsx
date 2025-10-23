import React from 'react';

const DataCard = ({ title, value, description, percentage, type }) => {
  const percentageClass = percentage && percentage.startsWith('-') ? 'negative' : 'positive';
  const isTotal = type === 'total';

  return (
    <div className={`data-card ${isTotal ? 'total' : ''}`}>
      <p className="card-title">{title}</p>
      <p className="card-value">{value}</p>
      <p className="card-description">{description}</p>
      {percentage && <span className={`percentage ${percentageClass}`}>{percentage}</span>}
    </div>
  );
};

export default DataCard;
