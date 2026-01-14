import { useState } from 'react';

const RefusalModal = ({ isOpen, onClose, onRefuse }) => {
  const [reason, setReason] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!reason.trim()) return;

    setSubmitting(true);
    try {
      await onRefuse({ reason });
      setReason('');
      onClose();
    } catch (error) {
      console.error('Error refusing:', error);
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
            Refuse Internship
          </h3>

          <form onSubmit={handleSubmit}>
            <div className="mb-4">
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Reason for Refusal *
              </label>
              <textarea
                value={reason}
                onChange={(e) => setReason(e.target.value)}
                className="input-field min-h-[120px]"
                placeholder="Please provide a reason for refusing this internship..."
                required
              />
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
                className="btn-danger"
                disabled={submitting || !reason.trim()}
              >
                {submitting ? 'Refusing...' : 'Refuse'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default RefusalModal;
