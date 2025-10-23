import React from 'react';
import { Line, Pie, Bar } from 'react-chartjs-2';
import { Chart as ChartJS } from 'chart.js/auto';


const Chart = ({ chartType, data, options }) => {
  return (
    <div>
      {chartType === "line" ?
        <Line data={data} options={options} />
        : chartType === "pie" ?
            <Pie data={data} options={options} />
            : <Bar data={data} options={options} />
      }
      
    </div>
  );
};
export default Chart;
