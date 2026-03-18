import { useEffect, useState } from "react";
import { useHashIndexes } from "../hooks/useHashIndexes";
import { useSearchData } from "../hooks/useSearchData";
import "../styles/SearchFormStyles.css";
import type { SearchRequest } from "../types/types";

type PayloadRecord = Record<string, unknown>;
const UNIQUE_INDEX = "IDETU";
const FIELD_LABELS: Record<string, string> = {
    NOM_USA: "Nom",
    PRENOM1: "Prenom",
    JONAIS: "Jour de naissance",
    MONAIS: "Mois de naissance",
    ANNAIS: "Annee de naissance",
    IDETU: "Identifiant etudiant",
};

const getFieldLabel = (field: string): string => FIELD_LABELS[field] || field;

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
    const { hashIndexes, error: hashIndexesError, fetchHashIndexes } = useHashIndexes();
    const [queryAttributes, setQueryAttributes] = useState<SearchRequest>({});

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

    const idetuField = hashIndexes.find((field) => field === UNIQUE_INDEX);
    const compositeFields = hashIndexes.filter((field) => field !== UNIQUE_INDEX);
    const isIdetuMode = !!idetuField && (queryAttributes[idetuField] || "").trim().length > 0;
    const isCompositeMode = compositeFields.some(
        (field) => (queryAttributes[field] || "").trim().length > 0
    );
    const hasNameColumn = normalizedResults.some((result) => !!result.name);

    const updateQueryField = (field: string, rawValue: string) => {
        const value = rawValue;
        setQueryAttributes((prev) => {
            const next = { ...prev };

            if (field === UNIQUE_INDEX && value.trim().length > 0) {
                compositeFields.forEach((compositeField) => {
                    delete next[compositeField];
                });
            }

            if (field !== UNIQUE_INDEX && value.trim().length > 0) {
                delete next[UNIQUE_INDEX];
            }

            if (value.trim().length === 0) {
                delete next[field];
            } else {
                next[field] = value;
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

            {/* Render search input fields with explicit OR groups. */}
            <div className="search-groups">
                {idetuField ? (
                    <div className="search-group unique-group">
                        <p className="group-title">Recherche par identifiant</p>
                        <p className="group-hint">Utiliser seulement {getFieldLabel(idetuField)}.</p>
                        <div className="search-input">
                            <p className="search-input-label">{getFieldLabel(idetuField)}:</p>
                            <input
                                type="text"
                                placeholder={`Enter ${getFieldLabel(idetuField)}`}
                                value={queryAttributes[idetuField] || ""}
                                onChange={(e) => updateQueryField(idetuField, e.target.value)}
                                disabled={isCompositeMode}
                            />
                        </div>
                    </div>
                ) : null}

                {idetuField && compositeFields.length > 0 ? <div className="search-or-divider" /> : null}

                <div className="search-group composite-group">
                    <p className="group-title">Recherche par informations personnelles</p>
                    <p className="group-hint">Remplir les champs du groupe indexé.</p>
                    <div className="search-inputs">
                        {compositeFields.map((index) => (
                            <div key={index} className="search-input">
                                <p className="search-input-label">{getFieldLabel(index)}:</p>
                                <input
                                    type="text"
                                    placeholder={`Enter ${getFieldLabel(index)}`}
                                    value={queryAttributes[index] || ""}
                                    onChange={(e) => updateQueryField(index, e.target.value)}
                                    disabled={isIdetuMode}
                                />
                            </div>
                        ))}
                    </div>
                </div>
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