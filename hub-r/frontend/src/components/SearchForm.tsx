import { useEffect, useState } from "react";
import { useHashIndexes } from "../hooks/useHashIndexes";
import { useSearchData } from "../hooks/useSearchData";
import "../styles/SearchFormStyles.css";
import type { SearchRequest } from "../types/types";

type PayloadRecord = Record<string, unknown>;

const toPayloadObject = (payloadJson: string): PayloadRecord => {
    try {
        const parsed = JSON.parse(payloadJson);
        return typeof parsed === "object" && parsed !== null ? parsed : {};
    } catch {
        return {};
    }
};

/**
 * This component is responsible for managing the search functionality of the application. It uses the useSearchData and useHashIndexes hooks to fetch search results and hash indexes from the backend API, and manages the state of the search query and results.
 * @returns A JSX element that represents the search interface, including input fields for the search query and a display of the search results.
 */
const SearchForm = () => {
    const { searchResults, error: searchError, isLoading, fetchSearchResults } = useSearchData();
    const { hashIndexes, hashIndexLabels, hashIndexGroups, error: hashIndexesError, fetchHashIndexes } = useHashIndexes();
    const [groupInputValues, setGroupInputValues] = useState<Record<string, string>>({});

    const fieldLabels = hashIndexes.reduce<Record<string, string>>((acc, field, idx) => {
        const label = hashIndexLabels[idx];
        if (typeof label === "string" && label.trim().length > 0) {
            acc[field] = label;
        }
        return acc;
    }, {});

    const getFieldLabel = (field: string): string => fieldLabels[field] || field;

    const normalizedResults = searchResults.map((result) => ({
        ...result,
        payloadObject:
            typeof result.payloadJson === "string"
                ? toPayloadObject(result.payloadJson)
                : (result.payloadJson as unknown as PayloadRecord),
    }));

    // Prioritize configured hash-index fields, then append other payload keys if present.
    const payloadKeys = Array.from(
        new Set(normalizedResults.flatMap((result) => Object.keys(result.payloadObject)))
    );
    const resultColumns = [...hashIndexes, ...payloadKeys.filter((key) => !hashIndexes.includes(key))];

    const configuredGroups = hashIndexGroups
        .map((group) => group.filter((field) => hashIndexes.includes(field)))
        .filter((group) => group.length > 0);
    const searchGroups = configuredGroups.length > 0
        ? configuredGroups
        : (hashIndexes.length > 0 ? [hashIndexes] : []);

    const getInputKey = (groupIndex: number, field: string): string => `${groupIndex}:${field}`;

    const activeGroupIndex = searchGroups.findIndex((group, currentGroupIndex) =>
        group.some((field) => (groupInputValues[getInputKey(currentGroupIndex, field)] || "").trim().length > 0)
    );

    const queryAttributes: SearchRequest = activeGroupIndex === -1
        ? {}
        : Object.fromEntries(
            (searchGroups[activeGroupIndex] || [])
                .map((field) => [field, groupInputValues[getInputKey(activeGroupIndex, field)] || ""] as const)
                .filter(([, value]) => value.trim().length > 0)
        );

    const hasNameColumn = normalizedResults.some((result) => !!result.name);

    const renderSearchGroup = (group: string[], groupIndex: number) => {
        const disabled = activeGroupIndex !== -1 && activeGroupIndex !== groupIndex;

        return (
            <div key={`group-${groupIndex}`} className="search-group">
                <p className="group-title">{`Recherche ${groupIndex + 1}`}</p>
                <p className="group-hint">Renseigner les champs de ce groupe.</p>
                <div className="search-inputs">
                    {group.map((field) => (
                        <div key={`${groupIndex}-${field}`} className="search-input">
                            <p className="search-input-label">{getFieldLabel(field)}:</p>
                            <input
                                type="text"
                                placeholder={`Enter ${getFieldLabel(field)}`}
                                value={groupInputValues[getInputKey(groupIndex, field)] || ""}
                                onChange={(e) => updateQueryField(field, groupIndex, e.target.value)}
                                disabled={disabled}
                            />
                        </div>
                    ))}
                </div>
            </div>
        );
    };

    const updateQueryField = (field: string, groupIndex: number, rawValue: string) => {
        const value = rawValue;
        setGroupInputValues((prev) => {
            const next = { ...prev };
            const currentKey = getInputKey(groupIndex, field);

            if (value.trim().length > 0) {
                Object.keys(next).forEach((existingField) => {
                    if (!existingField.startsWith(`${groupIndex}:`)) {
                        delete next[existingField];
                    }
                });
            }

            if (value.trim().length === 0) {
                delete next[currentKey];
            } else {
                next[currentKey] = value;
            }

            return next;
        });
    };
    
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

            {/* Render one search block per configured hash-index group. */}
            <div className="search-groups">
                {searchGroups.map(renderSearchGroup)}
            </div>
            <button onClick={() => fetchSearchResults(queryAttributes)}>Search</button>

            {/* Render search results */}
            <div className="search-results">
                {normalizedResults.length > 0 ? (
                    <div className="results-table-wrapper">
                        <table className="results-table">
                            <thead>
                                <tr>
                                    {hasNameColumn ? <th>NAME</th> : null}
                                    {resultColumns.map((column) => (
                                        <th key={column}>{getFieldLabel(column)}:</th>
                                    ))}
                                </tr>
                            </thead>
                            <tbody>
                                {normalizedResults.map((result, idx) => (
                                    <tr key={`${result.tag}-${idx}`}>
                                        {hasNameColumn ? <td>{result.name || "-"}</td> : null}
                                        {resultColumns.map((column) => (
                                            <td key={`${idx}-${column}`}>
                                                {result.payloadObject[column] != null
                                                    ? String(result.payloadObject[column])
                                                    : "-"}
                                            </td>
                                        ))}
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                ) : null}
            </div>
        </div>
    );
}

export default SearchForm;