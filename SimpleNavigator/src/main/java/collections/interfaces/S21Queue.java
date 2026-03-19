package collections.interfaces;

public interface S21Queue<T> {
  S21Queue<T> queue();
  void push(T value);
  T pop();
  T front();
  T back();
  boolean isEmpty();
}
