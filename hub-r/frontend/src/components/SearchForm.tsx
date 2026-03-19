import { useEffect, useState } from "react";
import { useHashIndexes } from "../hooks/useHashIndexes";
import { useSearchData } from "../hooks/useSearchData";
import "../styles/SearchFormStyles.css";
import type { SearchRequest } from "../types/types";

const parsePayloadJson = (payloadJson: string): Record<string, string> => {
    try {
        const parsed = JSON.parse(payloadJson) as unknown;
        if (parsed && typeof parsed === "object" && !Array.isArray(parsed)) {
            return Object.fromEntries(
                Object.entries(parsed).map(([key, value]) => [key, String(value)])
            );
        }
    } catch {
        // Ignore malformed payload and display an empty row.
    }

    return {};
};

/**
 * This component is responsible for managing the search functionality of the application. It uses the useSearchData and useHashIndexes hooks to fetch search results and hash indexes from the backend API, and manages the state of the search query and results.
 * @returns A JSX element that represents the search interface, including input fields for the search query and a display of the search results.
 */
const SearchForm = () => {
    const { searchResults, error: searchError, isLoading, fetchSearchResults } = useSearchData();
    const { hashIndexes, error: hashIndexesError, fetchHashIndexes } = useHashIndexes();
    const [queryAttributes, setQueryAttributes] = useState<SearchRequest>({});

    const parsedResults = searchResults.map((result) => ({
        ...result,
        payload: parsePayloadJson(result.payloadJson),
    }));

    const dynamicColumns = hashIndexes.length > 0
        ? hashIndexes
        : Array.from(
            new Set(
                parsedResults.flatMap((result) => Object.keys(result.payload))
            )
        );
    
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
                {parsedResults.length > 0 && (
                    <div className="results-table-wrapper">
                        <table className="results-table">
                            <thead>
                                <tr>
                                    {parsedResults.some((result) => Boolean(result.name)) ? <th>name</th> : null}
                                    <th>tag</th>
                                    {dynamicColumns.map((column) => (
                                        <th key={column}>{column}</th>
                                    ))}
                                </tr>
                            </thead>
                            <tbody>
                                {parsedResults.map((result, idx) => (
                                    <tr key={`${result.tag}-${idx}`}>
                                        {parsedResults.some((row) => Boolean(row.name)) ? <td>{result.name ?? "-"}</td> : null}
                                        <td>{result.tag}</td>
                                        {dynamicColumns.map((column) => (
                                            <td key={`${result.tag}-${idx}-${column}`}>{result.payload[column] ?? "-"}</td>
                                        ))}
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>
        </div>
    );
}

export default SearchForm;