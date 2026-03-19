import { useEffect, useState } from 'react';
import { useDeleteData } from '../hooks/useDeleteData';
import { useDistinctTags } from '../hooks/useDistinctTags';
import '../styles/deleteDataStyle.css';

/**
 * Component for deleting data based on a selected tag.
 * Fetches distinct tags from the backend and allows the user to select one for deletion.
 * @returns A JSX element that represents the delete data interface, including a dropdown for selecting tags and a button to trigger deletion. 
 *          Displays loading states and error messages as needed.
 */
export const DeleteData = () => {
    const [tag, setTag] = useState<string>('');
    const [validationError, setValidationError] = useState<string | null>(null);
    const { tags, fetchDistinctTags, isLoading, error } = useDistinctTags();
    const { handleDeleteData, isDeleting, message, errorDelete } = useDeleteData();

    useEffect(() => {
        fetchDistinctTags();
    }, [fetchDistinctTags]);

    const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        setValidationError(null);
        if (!tag || tag === '') {
            setValidationError('Please select a tag to delete');
            return;
        }
        await handleDeleteData(tag);
        setTag('');
        fetchDistinctTags();
    };

    return (
        <div className="container">
            <h2>Delete Data</h2>
            {isLoading && <p className='loading'>Loading tags...</p>}
            {error && <p className='error'>Error fetching tags: {error}</p>}
            {errorDelete && <p className='error'>Error deleting data: {errorDelete}</p>}
            {validationError && <p className='error'> {validationError} </p>}
            { tags.length === 0 && !isLoading && !error && <p className='error'>No tags available for deletion.</p> }
            
            {/* Display the form only if tags are available */}
            {tags.length > 0 && (
                <form onSubmit={handleSubmit} className="delete-form">
                    <label htmlFor="tag">Select a tag to delete:</label>
                    <select
                        id="tag"
                        value={tag}
                        onChange={(e) => setTag(e.target.value)}
                        required
                    >
                        <option value="">-- Select a tag --</option>
                        {tags.map((t) => (
                            <option key={t} value={t}>
                                {t}
                            </option>
                        ))}
                    </select>
                    <button className="delete-button" type="submit" disabled={isDeleting}>
                        {isDeleting ? 'Deleting...' : 'Delete'}
                    </button>
                </form>
            )}
            
            {message && <p className='success'>{message}</p>}
        </div>
    );
};
