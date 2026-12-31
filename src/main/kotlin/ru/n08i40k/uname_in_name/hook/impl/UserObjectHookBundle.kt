package ru.n08i40k.uname_in_name.hook.impl

import org.telegram.messenger.UserObject
import org.telegram.tgnet.TLObject
import ru.n08i40k.uname_in_name.Plugin
import ru.n08i40k.uname_in_name.hook.HookBundle
import ru.n08i40k.uname_in_name.hook.InstallHook
import ru.n08i40k.uname_in_name.util.USER_CLASS
import ru.n08i40k.uname_in_name.util.getPublicUsername

class UserObjectHookBundle : HookBundle() {
    override fun inject(before: InstallHook, after: InstallHook) {
        fun fmt(user: TLObject, source: String): String {
            val username = getPublicUsername(user)
                ?: return source

            return Plugin.getInstance()
                .template
                .replace("{o}", source)
                .replace("{u}", username)
        }

        after(
            UserObject::class.java.getDeclaredMethod(
                "getUserName",
                USER_CLASS,
            )
        ) { param ->
            val user = param.args[0] as? TLObject
                ?: return@after

            param.result = fmt(user, param.result as String)
        }

        after(
            UserObject::class.java.getDeclaredMethod(
                "getFirstName",
                USER_CLASS,
                Boolean::class.java
            )
        ) { param ->
            val user = param.args[0] as? TLObject
                ?: return@after

            param.result = fmt(user, param.result as String)
        }
    }
}
