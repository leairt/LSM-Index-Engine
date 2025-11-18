package bp2.index;

// za osnovu je uzet sa https://www.geeksforgeeks.org/java/java-program-to-implement-b-tree/
// - dopunjene su operacije find i delete (nije pravi delete nego je sa indikatorom)

// Java Program to Implement B+ Tree
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

// B+ Tree class with basic operations: insert and search
public class BPlusTree<T extends Comparable<T>> {
	// Root node of the tree
	private Node root;

	// Maximum number of keys per node
	private final int order;

	private int size;

	// Constructor to initialize the B+ Tree
	public BPlusTree(int order) {
		if (order < 3) {
			throw new IllegalArgumentException("Order must be at least 3");
		}
		this.root = new Node(true);
		this.order = order;
		this.size = 0;
	}

	// Find the appropriate leaf node for insertion
	private Node findLeaf(Item<T> key) {
		Node node = root;
		while (!node.isLeaf) {
			int i = 0;
			while (i < node.keys.size() && key.compareTo(node.keys.get(i)) >= 0) {
				i++;
			}
			node = node.children.get(i);
		}
		return node;
	}

	public int size() {		
		return this.size;
	}

	public int delete(T key, int rownum) {
		int result = delete(new Item<T>(key, rownum));		
		if(result > 0)
			size--;
		return result;
	}

	public int delete(Item<T> key) {
		Node node = findLeaf(key);

		// items exists
		int pos = Collections.binarySearch(node.keys, key);
		if(pos >= 0) {
			node.keys.get(pos).setDeleted(true);
			// System.err.println("Deleting key <" + key + ", " + key.getRownum() + "> from index on " + this.getClass().getSimpleName());
			return 1;
		}
		return 0;
	}

	public int insert(T key, int rownum) {
		int result = insert(new Item<T>(key, rownum));
		if(result > 0)
			size++;
		return result;
	}

	// Insert a key into the B+ Tree
	private int insert(Item<T> key) {
		Node leaf = findLeaf(key);

		// items exists
		int pos = Collections.binarySearch(leaf.keys, key);
		if(pos >= 0) {
			// if deleted -> remove delete flag
			if(leaf.keys.get(pos).isDeleted())
				leaf.keys.get(pos).setDeleted(false);
			return 0;
		}
		
		insertIntoLeaf(leaf, key);

		// Split the leaf node if it exceeds the order
		if (leaf.keys.size() > order - 1)
			splitLeaf(leaf);
		
		return 1;
	}

	// Insert into the leaf node
	private void insertIntoLeaf(Node leaf, Item<T> key) {
		int pos = Collections.binarySearch(leaf.keys, key);
		if (pos < 0) {
			pos = -(pos + 1);
		}
		leaf.keys.add(pos, key);
	}

	// Split a leaf node and update parent nodes
	private void splitLeaf(Node leaf) {
		int mid = (order + 1) / 2;
		Node newLeaf = new Node(true);

		// Move half the keys to the new leaf node
		newLeaf.keys.addAll(leaf.keys.subList(mid, leaf.keys.size()));
		leaf.keys.subList(mid, leaf.keys.size()).clear();

		newLeaf.next = leaf.next;
		leaf.next = newLeaf;

		// If the root splits, create a new root
		if (leaf == root) {
			Node newRoot = new Node(false);
			newRoot.keys.add(newLeaf.keys.get(0));
			newRoot.children.add(leaf);
			newRoot.children.add(newLeaf);
			root = newRoot;
		} else {
			insertIntoParent(leaf, newLeaf, newLeaf.keys.get(0));
		}
	}

	// Insert into the parent node after a leaf split
	private void insertIntoParent(Node left, Node right, Item<T> key) {
		Node parent = findParent(root, left);

		if (parent == null) {
			throw new RuntimeException("Parent node not found for insertion");
		}

		int pos = Collections.binarySearch(parent.keys, key);
		if (pos < 0) {
			pos = -(pos + 1);
		}

		parent.keys.add(pos, key);
		parent.children.add(pos + 1, right);

		// Split the internal node if it exceeds the order
		if (parent.keys.size() > order - 1) {
			splitInternal(parent);
		}
	}

	// Split an internal node
	private void splitInternal(Node internal) {
		int mid = (order + 1) / 2;
		Node newInternal = new Node(false);

		Item<T> mid_key = internal.keys.get(mid);   // 1) capture before any clears
				
		// Move half the keys to the new internal node
		newInternal.keys.addAll(internal.keys.subList(mid + 1, internal.keys.size()));
		internal.keys.subList(mid, internal.keys.size()).clear();

		// Move half the children to the new internal node
		newInternal.children.addAll(internal.children.subList(mid + 1, internal.children.size()));
		internal.children.subList(mid + 1, internal.children.size()).clear();

		// If the root splits, create a new root
		if (internal == root) {
			Node newRoot = new Node(false);
			newRoot.keys.add(mid_key);
			// newRoot.keys.add(internal.keys.get(mid));			
			newRoot.children.add(internal);
			newRoot.children.add(newInternal);
			root = newRoot;
		} else {
			if(internal.keys.contains(mid_key))
			 	internal.keys.remove(mid);
			insertIntoParent(internal, newInternal, mid_key);			
			// insertIntoParent(internal, newInternal, internal.keys.remove(mid));
		}
	}

	// Find the parent node of a given node
	private Node findParent(Node current, Node target) {
		if (current.isLeaf || current.children.isEmpty()) {
			return null;
		}

		for (int i = 0; i < current.children.size(); i++) {
			Node child = current.children.get(i);

			if (child == target) {
				// Parent found
				return current;
			}

			Node possibleParent = findParent(child, target);
			if (possibleParent != null) {
				return possibleParent;
			}
		}

		// Parent not found
		return null;
	}

	// Search for a key in the B+ Tree
	public boolean search(Item<T> key) {
		Node node = findLeaf(key);
		int pos = Collections.binarySearch(node.keys, key);
		return pos >= 0;
	}

	// Display the Tree (for debugging purposes)
	public void printTree() {
		printNode(root, 0);
	}

	private void printNode(Node node, int level) {
		System.out.println("Level " + level + ": " + node.keys);
		if(!node.isLeaf) {
			for (Node child : node.children) {
				printNode(child, level + 1);
			}
		}
	}

	public List<Item<T>> items() {
		List<Item<T>> list = new ArrayList<>();
		items(root, list);
		return list;
	}

	private void items(Node node, List<Item<T>> list) {
		if(node.isLeaf) 
			list.addAll(node.keys.stream()
					.filter(x -> !x.isDeleted())
					.collect(Collectors.toList()));
		else
			for (Node child : node.children)
				items(child, list);
	}

	public List<Item<T>> find(T key) {
		List<Item<T>> list = new ArrayList<>();
		find(root, key, list);
		return list;
	}

	private void find(Node node, T key, List<Item<T>> list) {
		if(node.isLeaf) {
			for(Item<T> item: node.keys) {
				if(item.getKey().compareTo(key) > 0)
					break;				
				if(item.getKey().equals(key) && !item.isDeleted())
					list.add(item);
			}
		}
		else			
			for(int i = 0; i < node.children.size(); i++) {
				Node child = node.children.get(i);			
				if(i > 0) {
					Item<T> item = node.keys.get(i - 1);
					if(item.getKey().compareTo(key) > 0)
					 	break;
				}
				find(child, key, list);
			}
	}

	// B+ Tree Node class to represent
	// internal and leaf nodes
	private class Node {
		// True for leaf nodes, False for internal nodes
		boolean isLeaf;

		// The keys stored in this node
		List<Item<T>> keys;

		// Children nodes (for internal nodes)
		List<Node> children;

		// Link to the next leaf node
		Node next;

		// Constructor to initialize a node
		public Node(boolean isLeaf) {
			this.isLeaf = isLeaf;
			this.keys = new ArrayList<>();
			this.children = new ArrayList<>();
			this.next = null;
		}
	}
}