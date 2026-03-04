import { useEffect, useState } from "react";
import { useHashIndexes } from "../hooks/useHashIndexes";
import { useSearchData } from "../hooks/useSearchData";
import "../styles/SearchFormStyles.css";
import type { SearchRequest } from "../types/types";

/**
 * This component is responsible for managing the search functionality of the application. It uses the useSearchData and useHashIndexes hooks to fetch search results and hash indexes from the backend API, and manages the state of the search query and results.
 * @returns A JSX element that represents the search interface, including input fields for the search query and a display of the search results.
 */
const SearchForm = () => {
    const { searchResults, error: searchError, isLoading, fetchSearchResults } = useSearchData();
    const { hashIndexes, error: hashIndexesError, fetchHashIndexes } = useHashIndexes();
    const [queryAttributes, setQueryAttributes] = useState<SearchRequest>({});
    
    useEffect(() => {
        fetchHashIndexes();
    }, [fetchHashIndexes]);

    if (isLoading) {
        return <div className="loading">Searching data...</div>;
    }

    return (
        <div className="search-form">
            {searchError && <div className="error">Error fetching search results: {searchError}</div>}
            {hashIndexesError && <div className="error">Error fetching hash indexes: {hashIndexesError}</div>}

            {/* Render search input fields based on hashIndexes */}
            <div className="search-inputs">
                {hashIndexes.map((index) => (
                    <div key={index} className="search-input">
                        <p className="search-input-label">{index}: </p>
                        <input
                            key={index}
                            type="text"
                            placeholder={`Enter ${index}`}
                            value={queryAttributes[index] || ''}
                            onChange={(e) => setQueryAttributes({
                                ...queryAttributes,
                                [index]: e.target.value
                            })}
                        />
                    </div>
                ))}
            </div>
            <button onClick={() => fetchSearchResults(queryAttributes)}>Search</button>

            {/* Render search results */}
            <div className="search-results">
                {searchResults && searchResults.length > 0 &&
                    searchResults.map((result, idx) => {
                        return (
                            <div key={idx} className="search-result">
                                <div className="result-header">
                                    {result.name ? <span className="name-badge">{result.name}</span> : null}
                                    <span className="tag-badge">{result.tag}</span>
                                </div>
                                <div className="payload">
                                    {Object.entries(typeof result.payloadJson === 'string'
                                        ? JSON.parse(result.payloadJson)
                                        : result.payloadJson).map(([key, value]) => (
                                            <div key={key} className="payload-field">
                                                <span className="field-key">{key}:</span>
                                                <span className="field-value">{String(value)}</span>
                                            </div>
                                        ))}
                                </div>
                            </div>
                        );
                    })}
            </div>
        </div>
    );
}

export default SearchForm;