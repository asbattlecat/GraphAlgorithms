package collections;

import model.Node;

// Реализация двусвязного списка
public class S21LinkedList<T> {
  private Node<T> head; // начало списка
  private Node<T> tail; // конец списка

  private int size;

  public S21LinkedList() {
    head = null;
    tail = null;

    size = 0;
  }

  // получение начала списка (голова)
  public Node<T> getHead() {
    return head;
  }

  // получение конца списка (хвост)
  public Node<T> getTail() {
    return tail;
  }

  public int getSize() {
    return size;
  }

  // добавление элемента в конец списка (хвост)
  public void pushBack(T data) {
    Node<T> node = new Node<>(data);

    if (isListEmpty()) {
      head = node;
    } else {
      node.setPrev(tail);
      tail.setNext(node);
    }
    tail = node;

    ++size;
  }

  // удаление элемента в конце списка (хвост)
  public T popBack() throws IllegalStateException {
    checkListNotEmpty();

    T data = tail.getData();

    if (size == 1) {
      head = null;
      tail = null;
    } else {
      tail = tail.getPrev();
      tail.setNext(null);
    }

    --size;

    return data;
  }

  // добавление элемента в начало списка (голова)
  public void pushFront(T data) {
    Node<T> node = new Node<>(data);

    if (isListEmpty()) {
      tail = node;
    } else {
      node.setNext(head);
      head.setPrev(node);
    }
    head = node;

    ++size;
  }

  // удаление элемента в начале списка (голова)
  public T popFront() throws IllegalStateException {
    checkListNotEmpty();

    T data = head.getData();

    if (size == 1) {
      head = null;
      tail = null;
    } else {
      head = head.getNext();
      head.setPrev(null);
    }

    --size;

    return data;
  }

  // взятие информации из начала списка (головы)
  public T peekFront() {
    checkListNotEmpty();

    return head.getData();
  }

  // взятие информации зи конца списка (хвост)
  public T peekBack() {
    checkListNotEmpty();
    return tail.getData();
  }

  // является ли лист пустым (нет элементов)
  private boolean isListEmpty() {
    return size == 0;
  }

  // проверка, что лист не пустой
  private void checkListNotEmpty() {
    if (isListEmpty()) {
      throw new IllegalStateException("Linked list is empty");
    }
  }
}
