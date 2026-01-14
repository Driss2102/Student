import { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { filiereService } from '../services';
import Spinner from '../components/Spinner';
import { toast } from 'react-toastify';

const FiliereForm = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const isEditMode = !!id;

  const [formData, setFormData] = useState({
    name: '',
    level: '',
  });
  const [loading, setLoading] = useState(false);
  const [initialLoading, setInitialLoading] = useState(isEditMode);

  useEffect(() => {
    if (isEditMode) {
      loadFiliere();
    }
  }, [id]);

  const loadFiliere = async () => {
    try {
      const data = await filiereService.getById(id);
      setFormData({
        name: data.name || '',
        level: data.level || '',
      });
    } catch (error) {
      toast.error('Error loading department');
      navigate('/filieres');
    } finally {
      setInitialLoading(false);
    }
  };

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      if (isEditMode) {
        await filiereService.update(id, formData);
        toast.success('Department updated successfully');
      } else {
        await filiereService.create(formData);
        toast.success('Department created successfully');
      }
      navigate('/filieres');
    } catch (error) {
      const message = error.response?.data?.message || 'Error saving department';
      toast.error(message);
    } finally {
      setLoading(false);
    }
  };

  const levels = ['License', 'Master', 'Engineer', 'PhD'];

  if (initialLoading) {
    return (
      <div className="flex justify-center items-center h-64">
        <Spinner size="lg" />
      </div>
    );
  }

  return (
    <div className="max-w-lg mx-auto">
      <h2 className="text-2xl font-bold text-gray-900 mb-6">
        {isEditMode ? 'Edit Department' : 'New Department'}
      </h2>

      <div className="card">
        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Name *
            </label>
            <input
              type="text"
              name="name"
              value={formData.name}
              onChange={handleChange}
              className="input-field"
              placeholder="e.g., Software Engineering"
              required
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Level *
            </label>
            <select
              name="level"
              value={formData.level}
              onChange={handleChange}
              className="input-field"
              required
            >
              <option value="">Select level</option>
              {levels.map((level) => (
                <option key={level} value={level}>
                  {level}
                </option>
              ))}
            </select>
          </div>

          <div className="flex justify-end space-x-4 pt-4">
            <button
              type="button"
              onClick={() => navigate('/filieres')}
              className="btn-secondary"
              disabled={loading}
            >
              Cancel
            </button>
            <button
              type="submit"
              className="btn-primary"
              disabled={loading}
            >
              {loading ? 'Saving...' : isEditMode ? 'Update' : 'Create'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default FiliereForm;
