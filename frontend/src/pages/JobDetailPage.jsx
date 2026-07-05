import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { api } from '../App';

export default function JobDetailPage() {
  const { jobId } = useParams();
  const [job, setJob] = useState(null);
  const [executions, setExecutions] = useState([]);
  const [logs, setLogs] = useState([]);

  const load = async () => {
    const [jobRes, execRes, logsRes] = await Promise.all([
      api.get(`/jobs/${jobId}`),
      api.get(`/jobs/${jobId}/executions`),
      api.get(`/jobs/${jobId}/logs`)
    ]);
    setJob(jobRes.data);
    setExecutions(execRes.data);
    setLogs(logsRes.data);
  };

  useEffect(() => { load(); }, [jobId]);

  const retry = async () => {
    await api.post(`/jobs/${jobId}/retry`);
    load();
  };

  return job ? (
    <div>
      <h2>Job {job.id}</h2>
      <p>Status: {job.status}</p>
      <p>Payload: {job.payload}</p>
      <p>Retry count: {job.retryCount}</p>
      {job.status === 'DEAD_LETTER' && <button onClick={retry}>Retry</button>}
      <h3>Executions</h3>
      <ul>{executions.map((execution) => <li key={execution.id}>Attempt {execution.attemptNumber}: {execution.status}</li>)}</ul>
      <h3>Logs</h3>
      <ul>{logs.map((log) => <li key={log.id}>{log.message}</li>)}</ul>
    </div>
  ) : <p>Loading...</p>;
}
