package com.aipose.camera.posematch.ui.screens.photoEdit.models

data class PhotoEditHistory(
    val undoStack: List<PhotoEditSnapshot> = emptyList(),
    val redoStack: List<PhotoEditSnapshot> = emptyList()
) {
    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun recorded(previous: PhotoEditSnapshot): PhotoEditHistory = PhotoEditHistory(
        undoStack = (undoStack + previous).takeLast(MAX_STEPS),
        redoStack = emptyList()
    )

    fun undone(current: PhotoEditSnapshot): PhotoEditHistory = PhotoEditHistory(
        undoStack = undoStack.dropLast(1),
        redoStack = redoStack + current
    )

    fun redone(current: PhotoEditSnapshot): PhotoEditHistory = PhotoEditHistory(
        undoStack = undoStack + current,
        redoStack = redoStack.dropLast(1)
    )

    private companion object {
        const val MAX_STEPS = 30
    }
}
