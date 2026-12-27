package pt.canja.api.platform.command

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.Ordered
import org.springframework.transaction.annotation.EnableTransactionManagement
import javax.sql.DataSource

@Configuration
@EnableTransactionManagement(order = TransactionConfig.INTERCEPTOR_ORDER)
class TransactionConfig {
    @Bean
    fun transactionManager(dataSource: DataSource) = CanjaTransactionManager(dataSource)

    companion object {
        const val INTERCEPTOR_ORDER = Ordered.LOWEST_PRECEDENCE - 1
    }
}
