package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetTotalSpentByCategoryUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private GetTotalSpentByCategoryUseCase useCase;

    @Test
    void shouldSumAllTransactionsForCategory() {
        when(transactionRepository.findAllByCategory(Category.PHARMA)).thenReturn(List.of(
                new Transaction("Farmácia A", 4550L, Category.PHARMA),
                new Transaction("Farmácia B", 5450L, Category.PHARMA)
        ));

        var total = useCase.execute(Category.PHARMA);

        assertEquals(10000L, total);
    }

    @Test
    void shouldReturnZeroWhenCategoryHasNoTransactions() {
        when(transactionRepository.findAllByCategory(Category.AUTO)).thenReturn(List.of());

        var total = useCase.execute(Category.AUTO);

        assertEquals(0L, total);
    }
}
