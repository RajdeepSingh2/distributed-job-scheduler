import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { api } from '../App';

export default function QueueDetailPage() {
  const { queueId } = useParams();
  const [queue, setQueue] = useState(null);
  const [stats, setStats] = useState(null);
  const [jobs, setJobs] = useState([]);
  const [form, setForm] = useState({ payload: '{"task":"SLEEP","durationMs":3000}', priority: 5, delaySeconds: 0, maxRetries: 3 });
  const [taskType, setTaskType] = useState('SLEEP');
  const navigate = useNavigate();

  const load = async () => {
    const [queueRes, statsRes, jobsRes] = await Promise.all([
      api.get(`/queues/${queueId}`),
      api.get(`/queues/${queueId}/stats`),
      api.get(`/queues/${queueId}/jobs`)
    ]);
    setQueue(queueRes.data);
    setStats(statsRes.data);
    setJobs(jobsRes.data);
  };

  useEffect(() => { load(); }, [queueId]);

  const createJob = async (e) => {
    e.preventDefault();
    let payload = form.payload;
    if (taskType === 'SLEEP') {
      payload = JSON.stringify({ task: 'SLEEP', durationMs: Number(form.durationMs || 3000) });
    } else if (taskType === 'COMPUTE') {
      payload = JSON.stringify({ task: 'COMPUTE', iterations: Number(form.iterations || 100000) });
    } else if (taskType === 'FAIL') {
      payload = JSON.stringify({ task: 'FAIL', message: form.message || 'Demo failure' });
    }
    await api.post(`/queues/${queueId}/jobs`, { payload, priority: Number(form.priority), delaySeconds: Number(form.delaySeconds), maxRetries: Number(form.maxRetries) });
    load();
  };

  const togglePause = async () => {
    await api.post(`/queues/${queueId}/${queue.paused ? 'resume' : 'pause'}`);
    load();
  };

  return queue && stats ? (
    <div>
      <h2>{queue.name}</h2>
      <div className="row">
        <span className={`badge ${queue.paused ? 'paused' : 'active'}`}>{queue.paused ? 'Paused' : 'Active'}</span>
        <button onClick={togglePause}>{queue.paused ? 'Resume' : 'Pause'}</button>
      </div>
      <div className="cards">
        <div className="card"><h3>Queued</h3><p>{stats.queued}</p></div>
        <div className="card"><h3>Running</h3><p>{stats.running}</p></div>
        <div className="card"><h3>Completed</h3><p>{stats.completed}</p></div>
        <div className="card"><h3>DLQ</h3><p>{stats.deadLetter}</p></div>
      </div>
      <form className="form-card" onSubmit={createJob}>
        <h3>Create Job</h3>
        <select value={taskType} onChange={(e) => setTaskType(e.target.value)}>
          <option value="SLEEP">SLEEP</option>
          <option value="COMPUTE">COMPUTE</option>
          <option value="FAIL">FAIL</option>
        </select>
        {taskType === 'SLEEP' && <input placeholder="Duration ms" onChange={(e) => setForm({ ...form, durationMs: e.target.value })} />}
        {taskType === 'COMPUTE' && <input placeholder="Iterations" onChange={(e) => setForm({ ...form, iterations: e.target.value })} />}
        {taskType === 'FAIL' && <input placeholder="Message" onChange={(e) => setForm({ ...form, message: e.target.value })} />}
        <input placeholder="Priority" value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value })} />
        <input placeholder="Delay seconds" value={form.delaySeconds} onChange={(e) => setForm({ ...form, delaySeconds: e.target.value })} />
        <input placeholder="Max retries" value={form.maxRetries} onChange={(e) => setForm({ ...form, maxRetries: e.target.value })} />
        <button type="submit">Submit</button>
      </form>
      <div className="list-card">
        {jobs.map((job) => (
          <div key={job.id} className="list-item">
            <div>
              <h3>Job #{job.id}</h3>
              <p>Status: {job.status}</p>
            </div>
            <button onClick={() => navigate(`/jobs/${job.id}`)}>Inspect</button>
          </div>
        ))}
      </div>
    </div>
  ) : <p>Loading...</p>;
}
