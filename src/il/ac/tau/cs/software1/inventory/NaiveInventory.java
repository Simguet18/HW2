package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	// TODO: add the fields:
	//       - an array of Collectibles (it may be larger than the number of items actually stored)
	//       - an int that counts how many items are actually stored
	private Collectible[] items ;
	private int count;

	public NaiveInventory() {
		items = new Collectible[INITIAL_CAPACITY];
		count = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		if (count == items.length){
			Collectible[] longItems = new Collectible[2*items.length];
			for (int i =0; i< count; i++){
				longItems[i]=items[i];
			}
			items = longItems;
		}
		items[count]=collectible;
		count++;

	}

	@Override
	public float getTotalWeight() {
		float sum = 0;
		for (int i=0; i<count;i++){
			sum = sum + items[i].getWeight();
		}
		return sum;
	}

	@Override
	public int getCurrentCount() {

		return count;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		
		return items;
	}
}
