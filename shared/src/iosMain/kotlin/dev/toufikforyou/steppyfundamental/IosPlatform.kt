package dev.toufikforyou.steppyfundamental

import dev.toufikforyou.steppyfundamental.store.Platform
import kotlinx.cinterop.BetaInteropApi
import platform.Foundation.NSDate
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSURLSession
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDefaults
import platform.Foundation.create
import platform.Foundation.dataTaskWithURL
import platform.Foundation.secondsFromGMT
import platform.Foundation.NSTimeZone
import platform.Foundation.localTimeZone
import platform.Foundation.timeIntervalSince1970
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import kotlin.math.floor

class IosPlatform : Platform {
    private val storage = NSUserDefaults.standardUserDefaults

    override fun today(): Int {
        val seconds = NSDate().timeIntervalSince1970 + NSTimeZone.localTimeZone.secondsFromGMT
        return floor(seconds / SECONDS_IN_DAY).toInt()
    }

    override fun read(key: String): String? = storage.stringForKey(key)

    override fun write(key: String, value: String) = storage.setObject(value, forKey = key)

    @OptIn(BetaInteropApi::class)
    override fun fetch(url: String, onResult: (String?) -> Unit) {
        val target = NSURL.URLWithString(url) ?: return onResult(null)
        NSURLSession.sharedSession.dataTaskWithURL(target) { data, _, _ ->
            val reply = data?.let { NSString.create(data = it, encoding = NSUTF8StringEncoding) }?.toString()
            dispatch_async(dispatch_get_main_queue()) { onResult(reply) }
        }.resume()
    }

    private companion object {
        const val SECONDS_IN_DAY = 86_400.0
    }
}
