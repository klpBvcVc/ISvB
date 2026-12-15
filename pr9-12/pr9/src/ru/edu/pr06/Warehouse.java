package ru.edu.pr06;

import java.util.*;

public final class Warehouse {
  public static final int MAX_BATCH = 1000;
  private final Map<String, StockItem> items = new LinkedHashMap<>();
  private final List<StockMovement> movements = new ArrayList<>();

  public void addItem(StockItem item) {
    if (item == null || items.putIfAbsent(item.getCode(), item.copy()) != null)
      throw new IllegalArgumentException("Пустая карточка или повтор кода");
  }

  public int itemsCount() {
    return items.size();
  }

  public List<StockMovement> getMovements() {
    return List.copyOf(movements);
  }

  public void receive(String code, int q) {
    move(code, q, MovementType.RECEIVE);
  }

  public void issue(String code, int q) {
    move(code, q, MovementType.ISSUE);
  }

  private void move(String code, int q, MovementType type) {
    StockItem item = items.get(code);
    if (item == null) throw new IllegalArgumentException("Неизвестный код");
    if (q < 1 || q > MAX_BATCH)
      throw new IllegalArgumentException("Размер партии от 1 до " + MAX_BATCH);
    if (type == MovementType.RECEIVE) item.increase(q);
    else item.decrease(q);
    movements.add(new StockMovement(code, type, q));
  }

  public List<StockItem> findByCategory(Category c) {
    List<StockItem> result = new ArrayList<>();
    for (StockItem item : items.values()) if (item.getCategory() == c) result.add(item.copy());
    return result;
  }

  public Map<Category, Integer> totalsByCategory() {
    Map<Category, Integer> totals = new EnumMap<>(Category.class);
    for (StockItem item : items.values())
      totals.merge(item.getCategory(), item.getQuantity(), Math::addExact);
    return totals;
  }

  public static List<StockMovement> addLargeMovements(Warehouse wh) {
    List<StockMovement> result = new ArrayList<>();
    for (StockMovement m : wh.movements) if (m.quantity() > 100) result.add(m);
    return result;
  }
}
