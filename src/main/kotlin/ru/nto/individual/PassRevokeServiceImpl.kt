package ru.nto.individual

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.LocalDateTime

@Service
class PassRevokeServiceImpl(
    private val passes: PassRepository,
    private val clock: Clock,
) : PassRevokeService {
    @Transactional
    override fun revoke(passId: Long): PassRevokeDto {
        val pass = passes.findById(passId).orElseThrow { PassNotFoundException() }

        if (pass.revokedAt == null) {
            pass.revokedAt = LocalDateTime.now(clock).withNano(0)
            passes.save(pass)
        }

        return PassRevokeDto(
            id = pass.id,
            revokedAt = requireNotNull(pass.revokedAt),
        )
    }
}
