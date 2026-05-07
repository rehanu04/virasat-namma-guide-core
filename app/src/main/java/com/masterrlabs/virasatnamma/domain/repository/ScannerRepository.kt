package com.masterrlabs.virasatnamma.domain.repository

import kotlinx.coroutines.flow.Flow

interface ScannerRepository {
    fun scanQrCode(): Flow<String?>
}