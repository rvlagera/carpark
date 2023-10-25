package dev.themobileapps.cp3.pos.configuration

import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.stereotype.Component

@Component
object ApplicationContextProvider : ApplicationContextAware {

    private var applicationContext: ApplicationContext? = null

    override fun setApplicationContext(context: ApplicationContext) {
        applicationContext = context
    }

    fun getBean(beanName: String): Any {
        return applicationContext!!.getBean(beanName)
    }
}
