import { exportMapRequest, importMapRequest, mazeMapRequest, randomMapRequest, searchRequest } from './client'
import { mockExportMap, mockImportMap, mockMazeMap, mockRandomMap, mockSearch } from './mockApi'



// Default is the Spring Boot backend. `npm run dev:mock` uses the mock instead.
const useMock = import.meta.env.VITE_API_MODE === 'mock'

console.info(`PathFinder API: ${useMock ? 'mock' : 'Spring Boot backend'}`)

export const api = useMock
    ? { search: mockSearch, exportMap: mockExportMap, importMap: mockImportMap, randomMap: mockRandomMap, mazeMap: mockMazeMap }
    : { search: searchRequest, exportMap: exportMapRequest, importMap: importMapRequest, randomMap: randomMapRequest, mazeMap: mazeMapRequest }