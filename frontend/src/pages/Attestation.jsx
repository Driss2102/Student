import { FiDownload, FiExternalLink, FiFileText, FiInfo } from 'react-icons/fi';
import { attestationService } from '../services';
import { useAuth } from '../context/AuthContext';

const Attestation = () => {
  const { user } = useAuth();

  const handleOpenTemplate = () => {
    attestationService.openTemplate();
  };

  const handleDownloadTemplate = () => {
    attestationService.downloadTemplate();
  };

  return (
    <div className="max-w-4xl mx-auto">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900">Attestation de Stage</h1>
        <p className="mt-2 text-gray-600">
          Téléchargez le modèle d'attestation de stage officiel
        </p>
      </div>

      {/* Info Card */}
      <div className="bg-blue-50 border border-blue-200 rounded-lg p-6 mb-8">
        <div className="flex items-start">
          <FiInfo className="w-6 h-6 text-blue-600 mt-0.5 mr-3 flex-shrink-0" />
          <div>
            <h3 className="text-lg font-semibold text-blue-900">Information</h3>
            <p className="mt-1 text-blue-800">
              Ce document est un modèle officiel d'attestation de stage. Une fois téléchargé, 
              vous pouvez l'imprimer et le remplir manuellement avec vos informations personnelles. 
              Le document doit ensuite être signé par votre encadrant pédagogique et 
              l'administrateur de l'établissement.
            </p>
          </div>
        </div>
      </div>

      {/* Main Card */}
      <div className="card">
        <div className="flex items-center mb-6">
          <div className="w-16 h-16 bg-primary-100 rounded-lg flex items-center justify-center mr-4">
            <FiFileText className="w-8 h-8 text-primary-600" />
          </div>
          <div>
            <h2 className="text-xl font-semibold text-gray-900">
              Modèle d'Attestation de Stage
            </h2>
            <p className="text-gray-500">Format HTML - Imprimable en PDF</p>
          </div>
        </div>

        <div className="border-t border-gray-200 pt-6">
          <h3 className="text-lg font-medium text-gray-900 mb-4">
            Le document contient les sections suivantes :
          </h3>
          
          <ul className="space-y-3 mb-6">
            <li className="flex items-start">
              <span className="w-2 h-2 bg-primary-500 rounded-full mt-2 mr-3"></span>
              <span className="text-gray-700">
                <strong>Informations de l'étudiant(e) :</strong> Nom, prénom, numéro d'étudiant, filière, année d'études
              </span>
            </li>
            <li className="flex items-start">
              <span className="w-2 h-2 bg-primary-500 rounded-full mt-2 mr-3"></span>
              <span className="text-gray-700">
                <strong>Informations du stage :</strong> Entreprise d'accueil, adresse, sujet, dates et durée
              </span>
            </li>
            <li className="flex items-start">
              <span className="w-2 h-2 bg-primary-500 rounded-full mt-2 mr-3"></span>
              <span className="text-gray-700">
                <strong>Encadrement :</strong> Encadrant pédagogique et encadrant en entreprise
              </span>
            </li>
            <li className="flex items-start">
              <span className="w-2 h-2 bg-primary-500 rounded-full mt-2 mr-3"></span>
              <span className="text-gray-700">
                <strong>Signatures :</strong> Espace pour les signatures de l'encadrant et de l'administrateur
              </span>
            </li>
            <li className="flex items-start">
              <span className="w-2 h-2 bg-primary-500 rounded-full mt-2 mr-3"></span>
              <span className="text-gray-700">
                <strong>Cachet officiel :</strong> Espace réservé pour le cachet de l'établissement
              </span>
            </li>
          </ul>

          <div className="flex flex-col sm:flex-row gap-4">
            <button
              onClick={handleOpenTemplate}
              className="btn btn-secondary flex items-center justify-center"
            >
              <FiExternalLink className="w-5 h-5 mr-2" />
              Voir le modèle
            </button>
            <button
              onClick={handleDownloadTemplate}
              className="btn btn-primary flex items-center justify-center"
            >
              <FiDownload className="w-5 h-5 mr-2" />
              Télécharger le modèle
            </button>
          </div>
        </div>
      </div>

      {/* Instructions Card */}
      <div className="card mt-6">
        <h3 className="text-lg font-semibold text-gray-900 mb-4">
          Instructions d'utilisation
        </h3>
        
        <ol className="space-y-4">
          <li className="flex items-start">
            <span className="flex-shrink-0 w-8 h-8 bg-primary-100 text-primary-700 rounded-full flex items-center justify-center font-semibold mr-3">
              1
            </span>
            <div>
              <p className="font-medium text-gray-900">Téléchargez le modèle</p>
              <p className="text-gray-600">Cliquez sur le bouton "Télécharger le modèle" pour obtenir le fichier HTML.</p>
            </div>
          </li>
          <li className="flex items-start">
            <span className="flex-shrink-0 w-8 h-8 bg-primary-100 text-primary-700 rounded-full flex items-center justify-center font-semibold mr-3">
              2
            </span>
            <div>
              <p className="font-medium text-gray-900">Ouvrez et imprimez</p>
              <p className="text-gray-600">Ouvrez le fichier dans votre navigateur et utilisez la fonction d'impression (Ctrl+P) pour l'imprimer ou le sauvegarder en PDF.</p>
            </div>
          </li>
          <li className="flex items-start">
            <span className="flex-shrink-0 w-8 h-8 bg-primary-100 text-primary-700 rounded-full flex items-center justify-center font-semibold mr-3">
              3
            </span>
            <div>
              <p className="font-medium text-gray-900">Remplissez les informations</p>
              <p className="text-gray-600">Complétez manuellement tous les champs avec vos informations personnelles et celles de votre stage.</p>
            </div>
          </li>
          <li className="flex items-start">
            <span className="flex-shrink-0 w-8 h-8 bg-primary-100 text-primary-700 rounded-full flex items-center justify-center font-semibold mr-3">
              4
            </span>
            <div>
              <p className="font-medium text-gray-900">Obtenez les signatures</p>
              <p className="text-gray-600">Faites signer le document par votre encadrant pédagogique et l'administrateur de l'établissement.</p>
            </div>
          </li>
          <li className="flex items-start">
            <span className="flex-shrink-0 w-8 h-8 bg-primary-100 text-primary-700 rounded-full flex items-center justify-center font-semibold mr-3">
              5
            </span>
            <div>
              <p className="font-medium text-gray-900">Cachet officiel</p>
              <p className="text-gray-600">Demandez l'apposition du cachet officiel de l'établissement pour valider le document.</p>
            </div>
          </li>
        </ol>
      </div>

      {/* Student Info (if logged in as student) */}
      {user && (
        <div className="card mt-6 bg-gray-50">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Vos informations
          </h3>
          <p className="text-gray-600 mb-4">
            Voici les informations que vous devrez reporter sur l'attestation :
          </p>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <span className="text-sm text-gray-500">Nom et Prénom</span>
              <p className="font-medium">{user.firstName} {user.lastName}</p>
            </div>
            <div>
              <span className="text-sm text-gray-500">Email</span>
              <p className="font-medium">{user.email}</p>
            </div>
            {user.year && (
              <div>
                <span className="text-sm text-gray-500">Année d'études</span>
                <p className="font-medium">{user.year}</p>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default Attestation;
