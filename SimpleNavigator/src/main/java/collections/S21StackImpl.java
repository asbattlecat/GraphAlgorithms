package collections;

import collections.interfaces.S21Stack;

public class S21StackImpl<T> implements S21Stack<T> {
  private final S21LinkedList<T> linkedList;

  public S21StackImpl() {
    linkedList = new S21LinkedList<>();
  }

  public S21StackImpl(S21LinkedList<T> list) {
    linkedList = list;
  }

  @Override
  public S21Stack<T> stack() {
    S21LinkedList<T> list = new S21LinkedList<>();
    return new S21StackImpl<>(list);
  }

  @Override
  public void push(T data) {
    linkedList.pushBack(data);
  }

  @Override
  public T pop() throws IllegalStateException {
    return linkedList.popBack();
  }

  @Override
  public T top() {
    return linkedList.peekBack();
  }

  @Override
  public int getSize() {
    return linkedList.getSize();
  }

  @Override
  public boolean isEmpty() {
    return linkedList.getSize() == 0;
  }
}
