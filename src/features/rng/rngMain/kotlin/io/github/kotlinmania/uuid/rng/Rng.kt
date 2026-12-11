// port-lint: source rng.rs
package io.github.kotlinmania.uuid.rng

import io.github.kotlinmania.getrandom.Fill
import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout

// Keeps our cfg's from becoming too convoluted in here
public interface Rng {
    public fun u128(): U128

    public fun u64(): ULong

    public fun u16(): UShort
}

public fun u128(): U128 = RngImp.u128()

public fun u64(): ULong = RngImp.u64()

public fun u16(): UShort = RngImp.u16()

// Using `getrandom`
public open class RngImp : Rng {
    public override fun u128(): U128 = Companion.u128()

    public override fun u64(): ULong = Companion.u64()

    public override fun u16(): UShort = Companion.u16()

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<RngImp> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "RngImp",
                    fields = emptyList(),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    RngImp()
                },
                { addr, value ->
                },
            )

        public fun typeLayout(): StructTypeLayout<RngImp> = TYPE_LAYOUT

        public fun u128(): U128 {
            val bytes = MutableList(16) { 0u.toUByte() }
            Fill(bytes).unwrapOrElse({ err ->
                // NB: getrandom.Error has no source; this is adequate display
                error("could not retrieve random bytes for uuid: $err")
            })
            return U128.fromLeBytes(bytes)
        }

        public fun u64(): ULong {
            val bytes = MutableList(8) { 0u.toUByte() }
            Fill(bytes).unwrapOrElse({ err ->
                // NB: getrandom.Error has no source; this is adequate display
                error("could not retrieve random bytes for uuid: $err")
            })
            return run {
                val bytesTmp0 = bytes
                ((bytesTmp0[7].toULong() shl 56) or (bytesTmp0[6].toULong() shl 48) or (bytesTmp0[5].toULong() shl 40) or (bytesTmp0[4].toULong() shl 32) or (bytesTmp0[3].toULong() shl 24) or (bytesTmp0[2].toULong() shl 16) or (bytesTmp0[1].toULong() shl 8) or bytesTmp0[0].toULong())
            }
        }

        public fun u16(): UShort {
            val bytes = MutableList(2) { 0u.toUByte() }
            Fill(bytes).unwrapOrElse({ err ->
                // NB: getrandom.Error has no source; this is adequate display
                error("could not retrieve random bytes for uuid: $err")
            })
            return run {
                val bytesTmp1 = bytes
                ((bytesTmp1[1].toInt() shl 8) or bytesTmp1[0].toInt()).toUShort()
            }
        }
    }
}
