package dev.notesmaker.core.domain.model

/** A session with its notes, for the details screen. [notes] is null until processing has produced them. */
public data class SessionDetails(val session: Session, val notes: Notes?)
