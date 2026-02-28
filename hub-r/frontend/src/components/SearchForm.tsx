import { useEffect, useState } from "react";
import { useHashIndexes } from "../hooks/useHashIndexes";
import { useSearchData } from "../hooks/useSearchData";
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

    if (hashIndexesError) {
        return <div className="error">Error fetching hash indexes: {hashIndexesError}</div>;
    }

    if (searchError) {
        return <div className="error">Error fetching search results: {searchError}</div>;
    }

    if (isLoading) {
        return <div className="loading">Searching data...</div>;
    }

    return (
        <div className="search-form">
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
                {searchResults.length > 0 ? (
                    searchResults.map((result, idx) => (
                        <div key={idx} className="search-result">
                            <h3>{result.tag}</h3>
                            <p>{result.payloadJson}</p>
                        </div>
                    ))
                ) : (
                    <p>No results found.</p>
                )}
            </div>
        </div>
    );
}

export default SearchForm;