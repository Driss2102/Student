import { useState, useEffect, useRef } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { internshipService } from '../services';
import StatusBadge from '../components/StatusBadge';
import ValidationModal from '../components/ValidationModal';
import RefusalModal from '../components/RefusalModal';
import Spinner from '../components/Spinner';
import { toast } from 'react-toastify';
import {
  FiEdit2,
  FiTrash2,
  FiSend,
  FiCheck,
  FiX,
  FiUpload,
  FiDownload,
  FiFileText,
  FiMapPin,
  FiCalendar,
  FiUser,
  FiBriefcase,
} from 'react-icons/fi';

const InternshipDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, isAdmin, isTeacher, isStudent } = useAuth();
  const fileInputRef = useRef(null);

  const [internship, setInternship] = useState(null);
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(false);
  const [showValidationModal, setShowValidationModal] = useState(false);
  const [showRefusalModal, setShowRefusalModal] = useState(false);

  useEffect(() => {
    loadInternship();
  }, [id]);

  const loadInternship = async () => {
    try {
      const data = await internshipService.getById(id);
      setInternship(data);
    } catch (error) {
      toast.error('Error loading internship');
      navigate('/internships');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async () => {
    setActionLoading(true);
    try {
      await internshipService.submit(id);
      toast.success('Internship submitted for validation');
      loadInternship();
    } catch (error) {
      const message = error.response?.data?.message || 'Error submitting internship';
      toast.error(message);
    } finally {
      setActionLoading(false);
    }
  };

  const handleValidate = async (validationData) => {
    try {
      await internshipService.validate(id, validationData);
      toast.success('Internship validated successfully');
      loadInternship();
    } catch (error) {
      const message = error.response?.data?.message || 'Error validating internship';
      toast.error(message);
      throw error;
    }
  };

  const handleRefuse = async (refusalData) => {
    try {
      await internshipService.refuse(id, refusalData);
      toast.success('Internship refused');
      loadInternship();
    } catch (error) {
      const message = error.response?.data?.message || 'Error refusing internship';
      toast.error(message);
      throw error;
    }
  };

  const handleDelete = async () => {
    if (!window.confirm('Are you sure you want to delete this internship?')) return;

    setActionLoading(true);
    try {
      await internshipService.delete(id);
      toast.success('Internship deleted successfully');
      navigate('/internships');
    } catch (error) {
      const message = error.response?.data?.message || 'Error deleting internship';
      toast.error(message);
    } finally {
      setActionLoading(false);
    }
  };

  const handleFileUpload = async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    if (file.type !== 'application/pdf') {
      toast.error('Only PDF files are allowed');
      return;
    }

    setActionLoading(true);
    try {
      await internshipService.uploadReport(id, file);
      toast.success('Report uploaded successfully');
      loadInternship();
    } catch (error) {
      toast.error('Error uploading report');
    } finally {
      setActionLoading(false);
    }
  };

  const handleDownloadReport = async () => {
    try {
      const blob = await internshipService.downloadReport(id);
      const url = window.URL.createObjectURL(blob);
      window.open(url, '_blank');
    } catch (error) {
      toast.error('Error downloading report');
    }
  };

  const handleDeleteReport = async () => {
    if (!window.confirm('Are you sure you want to delete this report?')) return;

    setActionLoading(true);
    try {
      await internshipService.deleteReport(id);
      toast.success('Report deleted successfully');
      loadInternship();
    } catch (error) {
      toast.error('Error deleting report');
    } finally {
      setActionLoading(false);
    }
  };

  const canEdit = () => {
    if (!internship) return false;
    if (isStudent() && internship.studentId === user.uid) {
      return internship.status === 'DRAFT' || internship.status === 'REFUSED';
    }
    return false;
  };

  const canSubmit = () => {
    if (!internship) return false;
    return isStudent() && 
           internship.studentId === user.uid && 
           internship.status === 'DRAFT';
  };

  const canValidate = () => {
    if (!internship) return false;
    return (isAdmin() || isTeacher()) && internship.status === 'PENDING_VALIDATION';
  };

  const canDelete = () => {
    if (!internship) return false;
    if (isAdmin()) return true;
    if (isStudent() && internship.studentId === user.uid && internship.status === 'DRAFT') {
      return true;
    }
    return false;
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <Spinner size="lg" />
      </div>
    );
  }

  if (!internship) {
    return (
      <div className="text-center py-12">
        <p className="text-gray-500">Internship not found</p>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      {/* Header */}
      <div className="flex items-start justify-between">
        <div>
          <h2 className="text-2xl font-bold text-gray-900 mb-2">{internship.subject}</h2>
          <StatusBadge status={internship.status} />
        </div>
        <div className="flex space-x-2">
          {canEdit() && (
            <Link to={`/internships/${id}/edit`} className="btn-secondary flex items-center">
              <FiEdit2 className="mr-2" />
              Edit
            </Link>
          )}
          {canDelete() && (
            <button
              onClick={handleDelete}
              className="btn-danger flex items-center"
              disabled={actionLoading}
            >
              <FiTrash2 className="mr-2" />
              Delete
            </button>
          )}
        </div>
      </div>

      {/* Refusal Reason */}
      {internship.refusalReason && (
        <div className="bg-red-50 border border-red-200 text-red-700 p-4 rounded-lg">
          <strong>Refusal Reason:</strong> {internship.refusalReason}
        </div>
      )}

      {/* Main Content */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left Column - Details */}
        <div className="lg:col-span-2 space-y-6">
          <div className="card">
            <h3 className="text-lg font-semibold mb-4">Description</h3>
            <p className="text-gray-600 whitespace-pre-wrap">{internship.description}</p>
          </div>

          <div className="card">
            <h3 className="text-lg font-semibold mb-4">Company Information</h3>
            <div className="space-y-3">
              <div className="flex items-center text-gray-600">
                <FiBriefcase className="w-5 h-5 mr-3 text-gray-400" />
                <span>{internship.companyName}</span>
              </div>
              <div className="flex items-center text-gray-600">
                <FiMapPin className="w-5 h-5 mr-3 text-gray-400" />
                <span>{internship.city}</span>
              </div>
              <div className="flex items-center text-gray-600">
                <FiCalendar className="w-5 h-5 mr-3 text-gray-400" />
                <span>
                  {new Date(internship.startDate).toLocaleDateString()} - {new Date(internship.endDate).toLocaleDateString()}
                </span>
              </div>
            </div>
          </div>

          {/* Report Section */}
          <div className="card">
            <h3 className="text-lg font-semibold mb-4">Report</h3>
            {internship.reportPath ? (
              <div className="flex items-center justify-between bg-gray-50 p-4 rounded-lg">
                <div className="flex items-center">
                  <FiFileText className="w-8 h-8 text-red-500 mr-3" />
                  <div>
                    <p className="font-medium">Report PDF</p>
                    <p className="text-sm text-gray-500">{internship.reportPath}</p>
                  </div>
                </div>
                <div className="flex space-x-2">
                  <button
                    onClick={handleDownloadReport}
                    className="btn-secondary flex items-center"
                  >
                    <FiDownload className="mr-2" />
                    View
                  </button>
                  {(isStudent() && internship.studentId === user.uid) && (
                    <button
                      onClick={handleDeleteReport}
                      className="btn-danger"
                      disabled={actionLoading}
                    >
                      <FiTrash2 />
                    </button>
                  )}
                </div>
              </div>
            ) : (
              <div className="text-center py-8 bg-gray-50 rounded-lg">
                <FiFileText className="w-12 h-12 text-gray-300 mx-auto mb-3" />
                <p className="text-gray-500 mb-4">No report uploaded yet</p>
                {isStudent() && internship.studentId === user.uid && (
                  <>
                    <input
                      type="file"
                      ref={fileInputRef}
                      onChange={handleFileUpload}
                      accept=".pdf"
                      className="hidden"
                    />
                    <button
                      onClick={() => fileInputRef.current?.click()}
                      className="btn-primary flex items-center mx-auto"
                      disabled={actionLoading}
                    >
                      <FiUpload className="mr-2" />
                      Upload Report
                    </button>
                  </>
                )}
              </div>
            )}
          </div>
        </div>

        {/* Right Column - Actions & Info */}
        <div className="space-y-6">
          {/* Student Info */}
          <div className="card">
            <h3 className="text-lg font-semibold mb-4">Student</h3>
            <div className="space-y-3">
              <div className="flex items-center text-gray-600">
                <FiUser className="w-5 h-5 mr-3 text-gray-400" />
                <span>{internship.studentName}</span>
              </div>
              <div className="text-sm text-gray-500">
                <p>{internship.studentFiliereName}</p>
                <p>Year: {internship.studentYear}</p>
              </div>
            </div>
          </div>

          {/* Supervisor Info */}
          {internship.supervisorName && (
            <div className="card">
              <h3 className="text-lg font-semibold mb-4">Supervisor</h3>
              <div className="flex items-center text-gray-600">
                <FiUser className="w-5 h-5 mr-3 text-gray-400" />
                <span>{internship.supervisorName}</span>
              </div>
            </div>
          )}

          {/* Actions */}
          <div className="card">
            <h3 className="text-lg font-semibold mb-4">Actions</h3>
            <div className="space-y-3">
              {canSubmit() && (
                <button
                  onClick={handleSubmit}
                  className="w-full btn-primary flex items-center justify-center"
                  disabled={actionLoading}
                >
                  <FiSend className="mr-2" />
                  Submit for Validation
                </button>
              )}

              {canValidate() && (
                <>
                  <button
                    onClick={() => setShowValidationModal(true)}
                    className="w-full btn-success flex items-center justify-center"
                    disabled={actionLoading}
                  >
                    <FiCheck className="mr-2" />
                    Validate
                  </button>
                  <button
                    onClick={() => setShowRefusalModal(true)}
                    className="w-full btn-danger flex items-center justify-center"
                    disabled={actionLoading}
                  >
                    <FiX className="mr-2" />
                    Refuse
                  </button>
                </>
              )}

              {!canSubmit() && !canValidate() && (
                <p className="text-gray-500 text-center text-sm">
                  No actions available for this internship
                </p>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Modals */}
      <ValidationModal
        isOpen={showValidationModal}
        onClose={() => setShowValidationModal(false)}
        onValidate={handleValidate}
        internship={internship}
      />

      <RefusalModal
        isOpen={showRefusalModal}
        onClose={() => setShowRefusalModal(false)}
        onRefuse={handleRefuse}
      />
    </div>
  );
};

export default InternshipDetail;
