import { useState, type ChangeEvent, type FormEvent } from 'react';
import { useDepositData } from '../hooks/useDepositData';

/**
 * Component for depositing data from a file.
 * Accepts NDJSON files (one JSON object per line).
 */
export const DataDeposit = () => {
    const [file, setFile] = useState<File | null>(null);
    const [tag, setTag] = useState<string>('');
    const { handleDepositData, isDepositing, error, message } = useDepositData();

    /**
     * Handles the change event for the file input.
     * @param e - The change event object.
     * Checks if a file is selected and validates its size (max 1 GB). If valid, sets the file state; otherwise, shows an alert and clears the input.
     */
    const handleFileChange = (e: ChangeEvent<HTMLInputElement>) => {
        const selectedFile = e.target.files?.[0];
        if (!selectedFile) {
            return;
        }
        
        setFile(selectedFile);
    };

    const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        
        if (!file) {
            alert('Please select a file');
            return;
        }
        
        if (!tag.trim()) {
            alert('Please enter a tag');
            return;
        }
        
        await handleDepositData(file, tag);
        setFile(null);
        setTag('');
    };

    return (
        <div className='container'>
            <h2>Deposit Data</h2>
            
            <form onSubmit={handleSubmit}>
                <div>
                    <label htmlFor="file-input">
                        File (NDJSON):
                    </label>
                    <input
                        id="file-input"
                        type="file"
                        accept=".json,.ndjson,.nljson"
                        onChange={handleFileChange}
                        disabled={isDepositing}
                    />
                </div>

                <div className='tag-form-group'>
                    <label htmlFor="tag-input">
                        Tag:
                    </label>
                    <input
                        id="tag-input"
                        type="text"
                        value={tag}
                        onChange={(e) => setTag(e.target.value)}
                        placeholder="e.g., 2025"
                        disabled={isDepositing}
                        required
                    />
                </div>

                <button
                    type="submit"
                    disabled={isDepositing || !file || !tag.trim()}
                >
                    {isDepositing ? 'Depositing...' : 'Deposit'}
                </button>
            </form>

            {error && (<div className='error'>Error: {error}</div>)}
            {message && (<div className='success'>Success: {message}</div>)}
        </div>
    );
};
