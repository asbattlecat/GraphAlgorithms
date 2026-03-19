package collections;

import collections.interfaces.S21Queue;

public class S21QueueImpl<T> implements S21Queue<T> {
  private final S21LinkedList<T> linkedList;

  public S21QueueImpl() {
    linkedList = new S21LinkedList<>();
  }

  public S21QueueImpl(S21LinkedList<T> list) {
    linkedList = list;
  }

  @Override
  public S21Queue<T> queue() {
    S21LinkedList<T> list = new S21LinkedList<>();
    return new S21QueueImpl<>(list);
  }

  @Override
  public void push(T value) {
    linkedList.pushBack(value);
  }

  @Override
  public T pop() {
    return linkedList.popFront();
  }

  @Override
  public T front() {
    return linkedList.peekFront();
  }

  @Override
  public T back() {
    return linkedList.peekBack();
  }

  @Override
  public boolean isEmpty() {
    return linkedList.getSize() == 0;
  }
}
