<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import NoteCard from './NoteCard.vue'
import Sortable from 'sortablejs'

const props = defineProps({
  notes: {
    type: Array,
    required: true
  },
  getTagById: {
    type: Function,
    required: true
  },
  formatDate: {
    type: Function,
    required: true
  }
})

const emit = defineEmits(['edit', 'delete', 'toggle-pin', 'duplicate', 'reorder'])

const listRef = ref(null)
let sortable = null

const handleEdit = (note) => {
  emit('edit', note)
}

const handleDelete = (noteId) => {
  emit('delete', noteId)
}

const handleTogglePin = (noteId) => {
  emit('toggle-pin', noteId)
}

const handleDuplicate = (note) => {
  emit('duplicate', note)
}

const initSortable = () => {
  if (!listRef.value) return
  
  sortable = new Sortable(listRef.value, {
    animation: 100,
    handle: '.drag-handle',
    ghostClass: 'sortable-ghost',
    chosenClass: 'sortable-chosen',
    dragClass: 'sortable-drag',
    onEnd: (evt) => {
      if (evt.oldIndex !== evt.newIndex) {
        const noteIds = props.notes.map(note => note.id)
        const [movedId] = noteIds.splice(evt.oldIndex, 1)
        noteIds.splice(evt.newIndex, 0, movedId)
        emit('reorder', noteIds)
      }
    },
    filter: '.pinned-note'
  })
}

const destroySortable = () => {
  if (sortable) {
    sortable.destroy()
    sortable = null
  }
}

onMounted(() => {
  nextTick(() => {
    initSortable()
  })
})

onUnmounted(() => {
  destroySortable()
})
</script>

<template>
  <div class="note-list">
    <div class="notes-grid" ref="listRef">
      <TransitionGroup name="note-list" tag="div" class="notes-inner">
        <NoteCard
          v-for="(note, index) in notes"
          :key="note.id"
          :note="note"
          :index="index"
          :get-tag-by-id="getTagById"
          :format-date="formatDate"
          :class="{ 'pinned-note': note.isPinned }"
          @edit="handleEdit(note)"
          @delete="handleDelete(note.id)"
          @toggle-pin="handleTogglePin(note.id)"
          @duplicate="handleDuplicate(note)"
        />
      </TransitionGroup>
    </div>
  </div>
</template>

<style scoped>
.note-list {
  width: 100%;
}

.notes-grid {
  width: 100%;
}

.notes-inner {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  width: 100%;
}

.note-list-enter-active,
.note-list-leave-active {
  transition: opacity 0.2s ease;
}

.note-list-enter-from {
  opacity: 0;
}

.note-list-leave-to {
  opacity: 0;
}

.note-list-move {
  transition: transform 0.2s ease;
}

.sortable-ghost {
  opacity: 0.4;
}

.sortable-chosen {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.sortable-drag {
  opacity: 0.9;
}

.pinned-note {
  order: -1;
}

@media (max-width: 1200px) {
  .notes-inner {
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 16px;
  }
}

@media (max-width: 768px) {
  .notes-inner {
    grid-template-columns: 1fr;
    gap: 16px;
  }
}
</style>
