package dio.budgeting.infrastructure.http.request;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;

import jakarta.validation.constraints.Min;

public record TransactionRequest(
    String description, 
    Category category, 
    @Min(value = 1, message = "O valor deve ser maior que zero") long amount) {
    public PersistTransactionInput toInput() {
        return new PersistTransactionInput(description, amount, category);
    }
}
