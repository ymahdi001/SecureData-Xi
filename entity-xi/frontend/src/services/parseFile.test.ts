import { describe, expect, it } from 'vitest';
import { parseFile } from './parseFile';

describe('parseFile', () => {
    it('parses a valid NDJSON file correctly', async () => {
        const fileContent = '{"key1":"value1"}\n{"key2":"value2"}';
        const file = new File([fileContent], 'test.ndjson');

        const result = await parseFile(file);
        expect(result).toEqual([{ key1: 'value1' }, { key2: 'value2' }]);
    });

    it('handles empty lines and trims whitespace', async () => {
        const fileContent = '\n  {"key":"value"}  \n\n';
        const file = new File([fileContent], 'test.ndjson');

        const result = await parseFile(file);
        expect(result).toEqual([{ key: 'value' }]);
    });

    it('throws an error for invalid JSON lines', async () => {
        const fileContent = '{"key1":"value1"}\ninvalid json\n{"key2":"value2"}';
        const file = new File([fileContent], 'test.ndjson');

        await expect(parseFile(file)).rejects.toThrow('Failed to parse the file. Please ensure it is in the correct format.');
    });

    it('throws an error for completely invalid files', async () => {
        const fileContent = 'not a json file';
        const file = new File([fileContent], 'test.ndjson');

        await expect(parseFile(file)).rejects.toThrow('Failed to parse the file. Please ensure it is in the correct format.');
    });

    it('removes keys with null or empty string values', async () => {
        const fileContent = '{"key1":"value1","key2":null,"key3":"","key4":"  "}';
        const file = new File([fileContent], 'test.ndjson');

        const result = await parseFile(file);
        expect(result).toEqual([{ key1: 'value1', key4: '  ' }]);
    });
});