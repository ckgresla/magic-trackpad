package io.github.ckgresla.magictrackpad.domain.resources

data class Result<T> (
    val value: T,
    val message: String
)