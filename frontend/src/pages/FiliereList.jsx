import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { filiereService } from '../services';
import Spinner from '../components/Spinner';
import { toast } from 'react-toastify';
import { FiPlus, FiEdit2, FiTrash2 } from 'react-icons/fi';

const FiliereList = () => {
  const [filieres, setFilieres] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadFilieres();
  }, []);

  const loadFilieres = async () => {
    try {
      const data = await filiereService.getAll();
      setFilieres(data);
    } catch (error) {
      toast.error('Error loading departments');
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this department?')) return;

    try {
      await filiereService.delete(id);
      toast.success('Department deleted successfully');
      loadFilieres();
    } catch (error) {
      toast.error('Error deleting department');
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-2xl font-bold text-gray-900">Departments</h2>
        <Link to="/filieres/new" className="btn-primary flex items-center">
          <FiPlus className="mr-2" />
          Add Department
        </Link>
      </div>

      <div className="card">
        {loading ? (
          <div className="py-12">
            <Spinner size="lg" />
          </div>
        ) : filieres.length === 0 ? (
          <div className="text-center py-12">
            <p className="text-gray-500">No departments found</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b">
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Name</th>
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Level</th>
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Actions</th>
                </tr>
              </thead>
              <tbody>
                {filieres.map((filiere) => (
                  <tr key={filiere.id} className="border-b hover:bg-gray-50">
                    <td className="py-3 px-4">
                      <p className="font-medium text-gray-900">{filiere.name}</p>
                    </td>
                    <td className="py-3 px-4">
                      <span className="badge bg-primary-100 text-primary-800">
                        {filiere.level}
                      </span>
                    </td>
                    <td className="py-3 px-4">
                      <div className="flex space-x-2">
                        <Link
                          to={`/filieres/${filiere.id}/edit`}
                          className="p-2 text-gray-600 hover:text-primary-600 hover:bg-gray-100 rounded-lg"
                        >
                          <FiEdit2 className="w-4 h-4" />
                        </Link>
                        <button
                          onClick={() => handleDelete(filiere.id)}
                          className="p-2 text-gray-600 hover:text-red-600 hover:bg-gray-100 rounded-lg"
                        >
                          <FiTrash2 className="w-4 h-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default FiliereList;
