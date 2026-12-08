// port-lint: tests external/slog_support.rs
package io.github.kotlinmania.uuid.external.slogsupport

import io.github.kotlinmania.slog.Discard
import io.github.kotlinmania.slog.Drain
import io.github.kotlinmania.slog.Logger
import io.github.kotlinmania.slog.crit
import io.github.kotlinmania.slog.o
import io.github.kotlinmania.uuid.new

public class SlogSupportInlineTests {
    @kotlin.test.Test
    public fun testSlogKv() {
        val root = Logger.root(Discard.fuse(), o())
        val u1 = new()
        crit(root, "test", "u1", u1)
    }
}
