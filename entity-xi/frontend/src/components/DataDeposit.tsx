import { useEffect, useRef, useState, type ChangeEvent, type FormEvent } from 'react';
import { useDepositData } from '../hooks/useDepositData';
import { useDistinctTags } from '../hooks/useDistinctTags';
import '../styles/dataDepositStyle.css';

/**
 * Component for depositing data from a file.
 * Accepts NDJSON files (one JSON object per line).
 */
export const DataDeposit = () => {
    const [file, setFile] = useState<File | null>(null);
    const [tag, setTag] = useState<string>('');
    const [validationError, setValidationError] = useState<string>('');
    const fileInputRef = useRef<HTMLInputElement>(null);
    const { handleDepositData, isDepositing, error, message } = useDepositData({ setFile });
    const { tags, fetchDistinctTags } = useDistinctTags();

    useEffect(() => {
        fetchDistinctTags();
    }, [fetchDistinctTags]);

    /**
     * Handles the change event for the file input.
     * @param e - The change event object.
     * Checks if a file is selected and validates its size (max 1 GB). If valid, sets the file state; otherwise, shows an error and clears the input.
     */
    const handleFileChange = (e: ChangeEvent<HTMLInputElement>) => {
        setFile(null);
        setValidationError('');
        const selectedFile = e.target.files?.[0];
        if (!selectedFile) {
            return;
        }
        
        const MAX_FILE_SIZE = 1 * 1024 * 1024 * 1024; 
        if (selectedFile.size > MAX_FILE_SIZE) {
            setValidationError('File size exceeds the maximum limit of 1 GB. Please select a smaller file.');
            e.target.value = '';
            return;
        }

        setFile(selectedFile);
    };

    const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        setValidationError('');
        
        if (!file) {
            setValidationError('Please select a file');
            return;
        }
        
        if (!tag.trim()) {
            setValidationError('Please enter a tag');
            return;
        }
        
        if (tags.includes(tag)) {
            setValidationError('The tag already exists. Please choose a different tag.');
            return;
        }

        await handleDepositData(file, tag);
        setFile(null);
        setTag('');
        
        if (fileInputRef.current) {
            fileInputRef.current.value = '';
        }

        await fetchDistinctTags(); // Refresh tags after successful deposit
    };

    return (
        <div className='container'>
            <h2>Deposit Data</h2>
            
            {validationError && (<div className='error'>{validationError}</div>)}
            {error && (<div className='error'>Error: {error}</div>)}
            
            <div className="deposit-form">
                <form onSubmit={handleSubmit}>
                    <div className="file-upload">
                        <label htmlFor="file-input">
                            Upload File:
                        </label>
                        <input
                            id="file-input"
                            type="file"
                            accept=".json,.ndjson,.nljson"
                            onChange={handleFileChange}
                            disabled={isDepositing}
                            ref={fileInputRef}
                            required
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
                        disabled={isDepositing}
                    >
                    {isDepositing ? 'Depositing...' : 'Deposit'}
                    </button>
                </form>
            </div>

            {message && (<div className='success'>Success: {message}</div>)}
        </div>
    );
};
