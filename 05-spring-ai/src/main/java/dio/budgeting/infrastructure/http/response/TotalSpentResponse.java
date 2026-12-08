package dio.budgeting.infrastructure.http.response;

import dio.budgeting.domain.Category;

public record TotalSpentResponse(Category category, Long total) {
}
