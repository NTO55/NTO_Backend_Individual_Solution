package ru.nto.individual

import org.springframework.stereotype.Service
import java.time.Clock
import java.time.LocalDateTime

@Service
class PassStatusServiceImpl(
    private val passes: PassRepository,
    private val scans: ScanRepository,
    private val clock: Clock,
) : PassStatusService {
    override fun status(passId: Long): PassStatus {
        val pass = passes.findById(passId).orElseThrow { PassNotFoundException() }
        val now = LocalDateTime.now(clock)

        if (pass.revokedAt != null) return PassStatus.BLOCKED
        if (now.isBefore(pass.validFrom)) return PassStatus.NOT_STARTED
        if (now.isAfter(pass.validTo)) return PassStatus.EXPIRED

        val entries = scans.countByPassIdAndDirectionAndScannedAtLessThanEqual(
            passId = passId,
            direction = "entry",
            now = now,
        )
        if (entries >= pass.maxEntries.toLong()) return PassStatus.EXHAUSTED

        return PassStatus.ACTIVE
    }
}
