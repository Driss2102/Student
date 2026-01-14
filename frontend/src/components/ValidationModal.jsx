import { useState, useEffect } from 'react';
import { userService } from '../services';
import Spinner from './Spinner';

const ValidationModal = ({ isOpen, onClose, onValidate, internship }) => {
  const [teachers, setTeachers] = useState([]);
  const [selectedSupervisor, setSelectedSupervisor] = useState('');
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (isOpen && internship?.studentFiliereId) {
      loadTeachers();
    }
  }, [isOpen, internship]);

  const loadTeachers = async () => {
    setLoading(true);
    try {
      const data = await userService.getTeachersByDepartment(internship.studentFiliereId);
      setTeachers(data);
    } catch (error) {
      console.error('Error loading teachers:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!selectedSupervisor) return;

    setSubmitting(true);
    try {
      await onValidate({ supervisorId: selectedSupervisor });
      onClose();
    } catch (error) {
      console.error('Error validating:', error);
    } finally {
      setSubmitting(false);
    }
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 overflow-y-auto">
      <div className="flex min-h-screen items-center justify-center p-4">
        <div className="fixed inset-0 bg-black bg-opacity-50" onClick={onClose} />

        <div className="relative bg-white rounded-xl shadow-xl max-w-md w-full p-6 z-10">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Validate Internship
          </h3>

          {loading ? (
            <div className="py-8">
              <Spinner />
            </div>
          ) : (
            <form onSubmit={handleSubmit}>
              <div className="mb-4">
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Assign Supervisor *
                </label>
                <select
                  value={selectedSupervisor}
                  onChange={(e) => setSelectedSupervisor(e.target.value)}
                  className="input-field"
                  required
                >
                  <option value="">Select a supervisor</option>
                  {teachers.map((teacher) => (
                    <option key={teacher.uid} value={teacher.uid}>
                      {teacher.firstName} {teacher.lastName}
                    </option>
                  ))}
                </select>
              </div>

              <div className="flex justify-end space-x-3">
                <button
                  type="button"
                  onClick={onClose}
                  className="btn-secondary"
                  disabled={submitting}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn-success"
                  disabled={submitting || !selectedSupervisor}
                >
                  {submitting ? 'Validating...' : 'Validate'}
                </button>
              </div>
            </form>
          )}
        </div>
      </div>
    </div>
  );
};

export default ValidationModal;
