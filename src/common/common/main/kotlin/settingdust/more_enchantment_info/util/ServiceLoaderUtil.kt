package settingdust.more_enchantment_info.util

import java.util.ServiceConfigurationError
import java.util.ServiceLoader

object ServiceLoaderUtil {
    inline fun <reified T> load(): ServiceLoader<T> = ServiceLoader.load(T::class.java)

    inline fun <reified T> findService(): T {
        // The merged NeoForge jar contains Java 21 and 25 providers. Discovery itself can fail
        // on the older JVM, and constructors check their Minecraft version before use.
        val providers = load<T>().iterator()
        val failure = IllegalStateException("No compatible provider for ${T::class.java.name}")
        while (true) {
            try {
                if (!providers.hasNext()) throw failure
                return providers.next()
            } catch (e: ServiceConfigurationError) {
                failure.addSuppressed(e)
            } catch (e: LinkageError) {
                failure.addSuppressed(e)
            }
        }
    }
}
