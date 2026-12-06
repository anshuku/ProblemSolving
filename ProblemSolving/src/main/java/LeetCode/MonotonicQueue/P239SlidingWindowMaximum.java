package LeetCode.MonotonicQueue;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.PriorityQueue;

/*
 * P239. Sliding Window Maximum - Hard
 * 
 * You are given an array of integers nums, there is a sliding window of size k which 
 * is moving from the very left of the array to the very right. You can only see the 
 * k numbers in the window. Each time the sliding window moves right by one position.
 * 
 * Return the max sliding window.
 * 
 * Constraints:
 * > 1 <= nums.length <= 10^5
 * > -10^4 <= nums[i] <= 10^4
 * > 1 <= k <= nums.length
 * 
 * PS - It's return the max in each sliding window not return the max sliding window.
 * 
 * Approach - Monotonic Queue/Deque, Heap
 */
public class P239SlidingWindowMaximum {

	public static void main(String[] args) {
		int[] nums = { 1, 3, -1, -3, 5, 3, 6, 7 };
		int k = 3;

//		int[] nums = { 3, 1, -1, -3, 5, 3, 6, 7 };
//		int k = 3;

//		int[] nums = { 1, 3, 1, 2, 0, 5 };
//		int k = 3;

//		int[] nums = { 9, 10, 9, -7, -4, -8, 2, -6 };
//		int k = 5;

//		int[] nums = { -7, -8, 7, 5, 7, 1, 6, 0 };
//		int k = 4;

		int[] maxWindowDeque = maxSlidingWindowDeque(nums, k);
		System.out.println("Deque: The max in the sliding window is: " + Arrays.toString(maxWindowDeque));

		int[] maxWindowHeap = maxSlidingWindowHeap(nums, k);
		System.out.println("Heap: The max in the sliding window is: " + Arrays.toString(maxWindowHeap));
	}

	// Monotonic Queue: Doubly Ended Queue / Deque
	// We need to return an array of integers that contains the largest element from
	// each window containing k elements. One way is to iterate over all windows and
	// then iterate over all the elements in a window to find the largest element.
	// There are total of n - k + 1 windows and it'd take O(k) to find the largest
	// element in each window. This brute force approach will lead to TLE.
	// Observation: The elements that come before the largest element will never be
	// selected as the largest element of any future windows. If we consider a
	// window [1,2,3,4,1]. As the window is sliding left to right, any window with
	// size 5 and the 1st 3 elements 1, 2, and 3 would also have the 4. However, one
	// couldn't ignore the items that follow the largest element. If we use the
	// above example, we cannot ignore the last element=1 since we may come across a
	// window from the 4th index (0-based indexing) until the 8th where 1 is the
	// largest element. The elements at indices 3 and 4 are those which will be
	// useful in following windows so we discard the 1st 3 elements and take into
	// account the elements at indices 3 and 4.
	// Let's consider the next element x. We need to add x to the window to consider
	// the next window. If x > 1, then we can now discard the 1 because x will be in
	// any future windows that 1 is in. If x > 4, we can also discard the 4 for same
	// reason.
	// In general, whenever we encounter a new element x, we want to discard all
	// elements that are less than (<=) x before adding x. If we've [63, 15, 8, 3]
	// and we encounter 12. Any future window with 8 or 3 will also contain 12, so
	// we discard them. After discarding them and adding 12, we've [63, 15, 12]. As
	// one can see, the elements are in descending order.
	// To perform these operations, we can use a monotonic queue as it supports
	// efficient insertion, deletion, and retrieval of elements from the ends of a
	// window. We will implement it with the deque data structure. A monotonic data
	// structure is one where the elements are always sorted. In this case, we want
	// a monotonically decreasing queue, which means that the elements in the queue
	// are always sorted descending. When we want to add a new element x, we
	// maintain the monotonic property by removing all elements less than (<=) x
	// before adding x.
	// We initialize a deque of integers which stores the indices of the "useful"
	// elements in the current window. The reason we need to store the indices
	// instead of the elements themselves is that we need to detect when elements
	// leave the window due to sliding too far to the right. We use an array to
	// store the result. By maintaining the monotonic decreasing property, the
	// largest element in the window must always be the 1st element in the deque or
	// nums[deque[0]].
	// We initialize the 1st window with the 1st k elements maintaining the
	// monotonic property. Then we iterate over the indices i in the range [k, n-1],
	// and for each element, we add its index to deque while maintaining the
	// monotonic property. We also remove the first element (max) in deque if it's
	// too far to the left (deque[0] == i - k). After these operations, deque will
	// correctly hold the indices of all useful elements in the current window in
	// decreasing order. Thus, we can push nums[deque[0]] to the answer.
	// One can see that the deque's size can never go above k at any time as we only
	// take into account the "useful" elements of the current window. There will be
	// k indices in the deque when all the elements of a window are sorted in
	// descending order. If there elements are not in that order, there will be some
	// useless elements and the size of the deque would be less than k.
	// As we consistently add the largest index to the end of the deque and remove
	// some other indices that correspond to useless elements, we're storing indices
	// in ascending order. When taking into account a window with the last element
	// at index i, all the deque's elements have indices which are greater than i-k.
	// Hence, the size of deque can never exceed k.
	// Time complexity - O(n), it's not O(n^2) even though there is a nested loop.
	// Each element can only be added to the deque once, which means the deque is
	// limited to n pushes. Every iteration of the while loop uses 1 pop, which
	// means the while loop will not iterate more than n times in total, across all
	// iterations of the for loop. In worst case, every element will be pushed and
	// popped once or O(2n).
	// Space complexity - The size of the deque can grow to a max size of k.
	private static int[] maxSlidingWindowDeque(int[] nums, int k) {
		int n = nums.length;
		int[] maxWindow = new int[n - k + 1];

		Deque<Integer> deque = new ArrayDeque<>();

		// Initialize the deque for the first window with k elements.
		for (int i = 0; i < k; i++) {
			while (!deque.isEmpty() && nums[deque.peekLast()] <= nums[i]) {
				deque.pollLast();
			}
			deque.offer(i); // offerLast() better than add() as it returns T/F instead of exception.
		}

		int index = 0;
		// Largest element of 1st window is the 1st answer element
		maxWindow[index++] = nums[deque.peekFirst()]; // or peek()

		// We iterate the next window of elements
		for (int i = k; i < n; i++) {
			// If the 1st index of the deque which represents the max = i - k, means it has
			// left the current window so we pop it.
			if (deque.peekFirst() == i - k) { // or peek()
				deque.pollFirst(); // or poll()
			}

			while (!deque.isEmpty() && nums[deque.peekLast()] <= nums[i]) {
				deque.pollLast();
			}

			deque.offerLast(i);
			// We push the largest element of the current window to the answer.
			maxWindow[index++] = nums[deque.peekFirst()];
		}

		return maxWindow;
	}

	// Max Heap: PriorityQueue - TLE
	// We maintain a max heap containing k elements, we just need to peek the top
	// element to populate the maxWindow array or result.
	public static int[] maxSlidingWindowHeap(int[] nums, int k) {
		int n = nums.length;
		int[] maxWindow = new int[n - k + 1];

		// Max Heap
		PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> Integer.compare(b, a));

		for (int i = 0; i < k; i++) {
			pq.offer(nums[i]);
		}

		int index = 0;
		maxWindow[index++] = pq.peek();

		for (int i = k; i < n; i++) {
			pq.remove(nums[i - k]);
			pq.offer(nums[i]);

			maxWindow[index++] = pq.peek();
		}

		return maxWindow;
	}

}
