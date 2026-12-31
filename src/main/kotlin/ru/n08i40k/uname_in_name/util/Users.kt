package ru.n08i40k.uname_in_name.util

import org.telegram.messenger.UserObject
import org.telegram.tgnet.TLObject
import org.telegram.ui.Cells.ChatMessageCell
import java.lang.reflect.Method

// user class depends on the client version
val USER_CLASS: Class<*> by lazy {
    getFirstAvailableClass(
        "org.telegram.tlgen.TLGen_User",
        "org.telegram.tgnet.TLRPC\$User"
    )
}

private val GET_PUBLIC_USERNAME_METHOD: Method by lazy {
    UserObject::class.java.getDeclaredMethod("getPublicUsername", USER_CLASS)
}

private val GET_CURRENT_USER_METHOD: Method by lazy {
    ChatMessageCell::class.java.getDeclaredMethod("getCurrentUser")
}

fun getPublicUsername(user: TLObject): String? =
    (GET_PUBLIC_USERNAME_METHOD.invoke(null, user) as String?)
        ?.takeUnless(String::isBlank)

fun getCurrentUser(cell: ChatMessageCell): TLObject? =
    GET_CURRENT_USER_METHOD.invoke(cell) as TLObject?

private fun getFirstAvailableClass(vararg names: String): Class<*> =
    names.firstNotNullOfOrNull { name ->
        try {
            Class.forName(name)
        } catch (_: ClassNotFoundException) {
            null
        }
    } ?: throw ClassNotFoundException(names.joinToString())
