import { useEffect, useState } from 'react';
import { api } from '../App';

export default function WorkersPage() {
  const [workers, setWorkers] = useState([]);
  useEffect(() => {
    api.get('/workers').then((response) => setWorkers(response.data));
  }, []);

  return (
    <div>
      <h2>Workers</h2>
      <div className="list-card">
        {workers.map((worker) => (
          <div key={worker.id} className="list-item">
            <div>
              <h3>{worker.workerId}</h3>
              <p>Status: {worker.status}</p>
              <p>Heartbeat: {worker.lastHeartbeatAt}</p>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
