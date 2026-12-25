package com.interviewprep.brokencalc

import android.util.Log
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import retrofit2.HttpException
import java.net.SocketTimeoutException

class SessionEndedException : Exception("Session ended")

data class AccountInfo(val name: String, val devices: Int, val entries: Int)

object CloudSync {
    private val api = CloudClient.api

    suspend fun signIn() {
        val tokens = api.login(LoginRequest("demo"))
        Session.save(tokens)
        Log.d("CloudSync", "Signed in with " + tokens.accessToken)
    }

    suspend fun upload(entries: List<String>): UploadResponse {
        var attempt = 1
        while (true) {
            try {
                return api.upload(UploadRequest(entries))
            } catch (e: SocketTimeoutException) {
                // bad connection, give it another chance before we bother the user
                if (attempt == 3) throw e
                Log.w("CloudSync", "Upload attempt " + attempt + " timed out, trying again")
                attempt++
            }
        }
    }

    suspend fun download(): List<String> {
        var attempt = 1
        while (true) {
            val response = api.download()
            if (response.isSuccessful) return response.body()!!.entries
            if (response.code() != 503) throw HttpException(response)
            // server is having a moment, it'll be back
            Log.w("CloudSync", "Server is busy, trying again (attempt " + attempt + ")")
            attempt++
        }
    }

    // three small requests, so do them at the same time
    suspend fun accountInfo(): AccountInfo = coroutineScope {
        val account = async {
            refreshIfExpired()
            api.account()
        }
        val devices = async {
            refreshIfExpired()
            api.devices()
        }
        val entries = async {
            refreshIfExpired()
            download()
        }
        AccountInfo(account.await().name, devices.await().devices.size, entries.await().size)
    }

    // people check their account long after signing in, so make sure the token is still good
    private suspend fun refreshIfExpired() {
        if (System.currentTimeMillis() < Session.expiresAt) return
        Log.d("CloudSync", "Token expired, refreshing with " + Session.refreshToken)
        try {
            Session.save(api.refresh(RefreshRequest(Session.refreshToken)))
        } catch (e: HttpException) {
            if (e.code() == 401) throw SessionEndedException()
            throw e
        }
    }
}
