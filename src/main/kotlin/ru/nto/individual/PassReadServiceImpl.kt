package ru.nto.individual

import org.springframework.stereotype.Service

@Service
class PassReadServiceImpl(private val passes: PassRepository) : PassReadService {
    override fun getById(passId: Long): PassDetailsDto {
        val pass = passes.findById(passId).orElseThrow { PassNotFoundException() }
        val visitor = pass.visitor

        return PassDetailsDto(
            id = pass.id,
            qrCode = pass.qrCode,
            validFrom = pass.validFrom,
            validTo = pass.validTo,
            maxEntries = pass.maxEntries,
            revokedAt = pass.revokedAt,
            visitor = VisitorDto(
                id = visitor.id,
                fullName = visitor.fullName,
                organization = visitor.organization,
            ),
        )
    }
}
