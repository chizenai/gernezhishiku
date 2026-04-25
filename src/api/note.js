import { apiClient } from './index'

export const noteApi = {
  getAllNotes(params = {}) {
    const query = new URLSearchParams(params).toString()
    return apiClient.get(`/notes${query ? `?${query}` : ''}`)
  },
  
  getNoteById(id) {
    return apiClient.get(`/notes/${id}`)
  },
  
  createNote(data) {
    return apiClient.post('/notes', data)
  },
  
  updateNote(id, data) {
    return apiClient.put(`/notes/${id}`, data)
  },
  
  deleteNote(id) {
    return apiClient.delete(`/notes/${id}`)
  },
  
  togglePin(id) {
    return apiClient.put(`/notes/${id}/pin`)
  },
  
  duplicateNote(id) {
    return apiClient.post(`/notes/${id}/duplicate`)
  },
  
  reorderNotes(noteIds) {
    return apiClient.post('/notes/reorder', { noteIds })
  },
  
  getVersions(noteId) {
    return apiClient.get(`/notes/${noteId}/versions`)
  },
  
  getVersion(noteId, versionId) {
    return apiClient.get(`/notes/${noteId}/versions/${versionId}`)
  },
  
  restoreVersion(noteId, versionId) {
    return apiClient.post(`/notes/${noteId}/versions/${versionId}/restore`)
  },
  
  saveDraft(noteId, data) {
    return apiClient.post(`/notes/${noteId}/versions/draft`, data)
  },
  
  getLatestDraft(noteId) {
    return apiClient.get(`/notes/${noteId}/versions/draft/latest`)
  }
}

export default noteApi
