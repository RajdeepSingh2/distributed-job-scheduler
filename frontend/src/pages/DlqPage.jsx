import { useEffect, useState } from 'react';
import { api } from '../App';

export default function DlqPage() {
  const [entries, setEntries] = useState([]);
  useEffect(() => {
    const load = async () => {
      const response = await api.get('/queues/1/dlq');
      setEntries(response.data);
    };
    load();
  }, []);

  return (
    <div>
      <h2>Dead Letter Queue</h2>
      <div className="list-card">
        {entries.map((entry) => (
          <div key={entry.id} className="list-item">
            <div>
              <h3>Job #{entry.jobId}</h3>
              <p>{entry.reason}</p>
            </div>
            <button onClick={() => api.post(`/dlq/${entry.id}/retry`)}>Retry</button>
          </div>
        ))}
      </div>
    </div>
  );
}
