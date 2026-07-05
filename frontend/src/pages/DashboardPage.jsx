import { useEffect, useState } from 'react';
import { Doughnut } from 'react-chartjs-2';
import { Chart as ChartJS, ArcElement, Tooltip, Legend } from 'chart.js';
import { api } from '../App';

ChartJS.register(ArcElement, Tooltip, Legend);

export default function DashboardPage() {
  const [summary, setSummary] = useState(null);
  const [distribution, setDistribution] = useState([]);
  const [loading, setLoading] = useState(true);
  useEffect(() => {
    const load = async () => {
      const [s, d] = await Promise.all([api.get('/dashboard/summary'), api.get('/dashboard/status-distribution')]);
      setSummary(s.data);
      setDistribution(d.data);
      setLoading(false);
    };
    load();
  }, []);

  if (loading) return <p>Loading...</p>;

  const chartData = {
    labels: distribution.map((item) => item.status),
    datasets: [{ data: distribution.map((item) => item.count), backgroundColor: ['#4f46e5', '#0f766e', '#f59e0b', '#dc2626', '#64748b'] }]
  };

  return (
    <div>
      <h2>Dashboard</h2>
      <div className="cards">
        <div className="card"><h3>Queued</h3><p>{summary.queued}</p></div>
        <div className="card"><h3>Running</h3><p>{summary.running}</p></div>
        <div className="card"><h3>Completed</h3><p>{summary.completed}</p></div>
        <div className="card"><h3>DLQ</h3><p>{summary.deadLetter}</p></div>
        <div className="card"><h3>Online Workers</h3><p>{summary.onlineWorkers}</p></div>
      </div>
      <div className="chart-card">
        <h3>Status Distribution</h3>
        <Doughnut data={chartData} />
      </div>
    </div>
  );
}
