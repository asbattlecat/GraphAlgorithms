package collections.interfaces;

public interface S21Stack<T> {
  S21Stack<T> stack();
  void push(T value);
  T pop();
  T top();
  boolean isEmpty();
  int getSize();
}
