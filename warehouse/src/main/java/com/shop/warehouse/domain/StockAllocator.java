package com.shop.warehouse.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Чистый (без Spring) алгоритм жадного распределения списаний.
 *
 * На вход получает строки остатков, УЖЕ отсортированные по quantity по убыванию
 * (их отдаёт репозиторий запросом SELECT ... FOR UPDATE — ORDER BY quantity DESC),
 * и запрошенное количество. Распределяет «от самых полных бинов»: из первой строки
 * берёт максимум возможного, остаток запроса переносит на следующую строку.
 *
 * Выделен в домен, чтобы алгоритм можно было тестировать и изучать отдельно от
 * транзакционного кода: сервис (WmsService) отвечает за блокировки, списания,
 * movements и откат, алгоритм — только за вычисление распределения.
 */
public final class StockAllocator {

    private StockAllocator() {
    }

    /**
     * Строка остатка на входе алгоритма. sourceIndex — позиция строки во входном
     * списке (для обратного маппинга распределения на JPA-сущность в сервисе).
     */
    public record StockRow(int sourceIndex, long warehouseId, long binId, int quantity) {
    }

    /** Одно частичное списание из конкретной ячейки (allocation из Python-формы). */
    public record Allocation(int sourceIndex, long warehouseId, long binId, long deducted) {
    }

    /** Результат распределения: список списаний и суммарно набранное количество. */
    public record AllocationResult(List<Allocation> allocations, int totalDeducted) {

        /** Хватило ли распределения на весь запрос. */
        public boolean fullyCovered(int requested) {
            return totalDeducted >= requested;
        }
    }

    /**
     * Жадно распределяет requested по строкам в заданном порядке.
     *
     * Строки с quantity <= 0 пропускаются (в Python — `if deduct <= 0: continue`),
     * распределение останавливается, когда запрос набран (в Python — `if remaining <= 0: break`).
     */
    public static AllocationResult allocate(List<StockRow> stockRows, int requested) {
        List<Allocation> allocations = new ArrayList<>();
        int remaining = requested <= 0 ? 0 : requested;
        for (StockRow row : stockRows) {
            if (remaining <= 0) {
                break;
            }
            int deduct = Math.min(row.quantity(), remaining);
            if (deduct <= 0) {
                continue;
            }
            allocations.add(new Allocation(row.sourceIndex(), row.warehouseId(), row.binId(), deduct));
            remaining -= deduct;
        }
        return new AllocationResult(allocations, requested - remaining);
    }
}
