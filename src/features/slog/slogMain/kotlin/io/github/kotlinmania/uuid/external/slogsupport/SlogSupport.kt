// port-lint: source external/slog_support.rs
package io.github.kotlinmania.uuid.external.slogsupport

import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.slog.Error
import io.github.kotlinmania.slog.Key
import io.github.kotlinmania.slog.Record
import io.github.kotlinmania.slog.Serializer
import io.github.kotlinmania.uuid.Uuid
import io.github.kotlinmania.uuid.nonnil.NonNilUuid

public fun Uuid.serialize(arg0: Record, key: Key, serializer: Serializer): Result<Unit, Error> = serializer.emitArguments(key, "${this}")

public fun NonNilUuid.serialize(record: Record, key: Key, serializer: Serializer): Result<Unit, Error> = Uuid.from(this).serialize(record, key, serializer)
