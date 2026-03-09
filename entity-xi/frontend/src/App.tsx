import { useState } from 'react';
import { DataDeposit } from './components/DataDeposit';
import { DeleteData } from './components/DeleteData';
import './styles/common.css';

function App() {
  const [isDeleteMode, setIsDeleteMode] = useState(false);
  const [isUploadMode, setIsUploadMode] = useState(false);

  const setUploadMode = (value: boolean) => {
    setIsUploadMode(value);
    if (value) {
      setIsDeleteMode(false);
    }
  }

  const setDeleteMode = (value: boolean) => {
    setIsDeleteMode(value);
    if (value) {
      setIsUploadMode(false);
    }
  }

  return (
    <>
      <div className="header">
        <h1>Data NoCenter</h1>
        <div className="right-header">
          {((isDeleteMode && !isUploadMode) || (!isDeleteMode && !isUploadMode)) && <button onClick={() => setUploadMode(true)}>Upload Data</button>}
          {((!isDeleteMode && isUploadMode) || (!isDeleteMode && !isUploadMode)) && <button onClick={() => setDeleteMode(true)}>Delete Data</button>}
        </div>
      </div>
      {isDeleteMode && <DeleteData />}
      {isUploadMode && <DataDeposit />}
    </>
  )
}

export default App
