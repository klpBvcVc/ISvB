package ru.edu.pr06;

public final class StockItem {
  private final String code, name;
  private final Category category;
  private int quantity;

  public StockItem(String code, String name, Category category, int quantity) {
    if (code == null
        || code.isBlank()
        || name == null
        || name.isBlank()
        || category == null
        || quantity < 0) throw new IllegalArgumentException("Некорректная карточка");
    this.code = code.strip();
    this.name = name.strip();
    this.category = category;
    this.quantity = quantity;
  }

  public void increase(int q) {
    if (q <= 0 || q > Integer.MAX_VALUE - quantity)
      throw new IllegalArgumentException("Недопустимый приход");
    quantity += q;
  }

  public void decrease(int q) {
    if (q <= 0 || q > quantity) throw new IllegalArgumentException("Недопустимый расход");
    quantity -= q;
  }

  public String getCode() {
    return code;
  }

  public String getName() {
    return name;
  }

  public Category getCategory() {
    return category;
  }

  public int getQuantity() {
    return quantity;
  }

  StockItem copy() {
    return new StockItem(code, name, category, quantity);
  }

  @Override
  public String toString() {
    return code + " " + name + " " + category + " " + quantity;
  }
}
