import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../App';

export default function ProjectsPage() {
  const [projects, setProjects] = useState([]);
  const [form, setForm] = useState({ name: '', description: '' });
  const [queueForm, setQueueForm] = useState({ projectId: '', name: '', description: '', concurrencyLimit: 1 });
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const load = async () => {
    const response = await api.get('/projects');
    setProjects(response.data);
  };

  useEffect(() => { load(); }, []);

  const createProject = async (e) => {
    e.preventDefault();
    try {
      await api.post('/projects', form);
      setForm({ name: '', description: '' });
      load();
    } catch (err) {
      setError(err.response?.data?.error || 'Could not create project');
    }
  };

  const createQueue = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/projects/${queueForm.projectId}/queues`, {
        name: queueForm.name,
        description: queueForm.description,
        concurrencyLimit: Number(queueForm.concurrencyLimit)
      });
      setQueueForm({ projectId: '', name: '', description: '', concurrencyLimit: 1 });
      load();
    } catch (err) {
      setError(err.response?.data?.error || 'Could not create queue');
    }
  };

  return (
    <div>
      <h2>Projects</h2>
      {error && <p className="error">{error}</p>}
      <div className="cards">
        <form className="form-card" onSubmit={createProject}>
          <h3>Create Project</h3>
          <input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="Project name" />
          <input value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} placeholder="Description" />
          <button type="submit">Create</button>
        </form>
        <form className="form-card" onSubmit={createQueue}>
          <h3>Create Queue</h3>
          <select value={queueForm.projectId} onChange={(e) => setQueueForm({ ...queueForm, projectId: e.target.value })}>
            <option value="">Select project</option>
            {projects.map((project) => <option key={project.id} value={project.id}>{project.name}</option>)}
          </select>
          <input value={queueForm.name} onChange={(e) => setQueueForm({ ...queueForm, name: e.target.value })} placeholder="Queue name" />
          <input value={queueForm.description} onChange={(e) => setQueueForm({ ...queueForm, description: e.target.value })} placeholder="Description" />
          <input type="number" value={queueForm.concurrencyLimit} onChange={(e) => setQueueForm({ ...queueForm, concurrencyLimit: e.target.value })} />
          <button type="submit">Create Queue</button>
        </form>
      </div>
      <div className="list-card">
        {projects.map((project) => (
          <div key={project.id} className="list-item">
            <div>
              <h3>{project.name}</h3>
              <p>{project.description}</p>
            </div>
            <button onClick={() => navigate(`/queues/${project.id}`)}>Open</button>
          </div>
        ))}
      </div>
    </div>
  );
}
