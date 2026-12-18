package LeetCode.BinarySearch;

/*
 * P1011. Capacity To Ship Packages Within D Days - Medium
 * 
 * A conveyor belt has packages that must be shipped from one port to another within days days.
 * 
 * The ith package on the conveyor belt has a weight of weights[i]. Each day, we 
 * load the ship with packages on the conveyor belt (in the order given by weights). 
 * We may not load more weight than the maximum weight capacity of the ship.
 * 
 * Return the least weight capacity of the ship that will result in all 
 * the packages on the conveyor belt being shipped within days days.
 * 
 * Approach - Binary Search
 */
public class P1011CapacityToShipPackagesWithinDDays {

	public static void main(String[] args) {
		int[] weights = { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
		int days = 5;

		int leastCapacity = shipWithinDays(weights, days);
		System.out.println("The lease weight capacity of the ship to ship in give days: " + leastCapacity);
	}

	// Binary Search
	// We've a ship having some capacity, and it can ship packages (in order given
	// by weights) having a total weight <= its capacity each day. The task is to
	// find the minimum capacity of the ship so that we can ship all the packages
	// within the given days. The intuition is to start with checking the ship
	// capacity = largest weight in weights, say w. The ship's capacity cannot be
	// smaller than w. We check if it's possible to ship all the packages within
	// given days, using w as the capacity of the ship. If we're able to ship all
	// the packages within the required days, we've have w as the answer.
	// Otherwise, we increment the capacity and try with w + 1. If we're able to
	// ship the packages within the required days now, w + 1 is the answer, else we
	// increment the capacity to w + 2. In worst case, the capacity chosen equals to
	// the sum of all the weights in weights and send them all in one day. So, the
	// range starts from the largest weight and goes until the sum of the weights in
	// weights. If we iterate within this range, then time limit will exceed. In
	// worst case, we might need to check the ship's capacity from the largest
	// weight (500) to the sum of all elements n*500 (as per constraints). This
	// leads to O(n*500 - 500) or O(500n) different values of capacity. For each
	// capacity, we need to iterate over all the elements of weights to check
	// whether we can ship the packages in the required number of days, which
	// then requires O(n) time per capacity. Total time = O(n*n*500) = O(n^2*500).
	// This leads to TLE as n = 5*10^4.
	// Observations for optimizing: If we cannot ship the packages in the required
	// days with capacity A, we can never ship packages with a capacity < A. Also,
	// if we can ship the packages in the required days with capacity B, we can
	// always ship them with a capacity > B. So, the optimal capacity lies between
	// [A+1, B] (both inclusive).
	// The scenario where our task is to search for an element X from a given range
	// (L, R) where all values >= X satisfy it (or vice-versa), can be solved
	// optimally with a binary search algorithm. In binary search, we repeatedly
	// divide the solution space where the answer could be in half until the range
	// contains just 1 element.
	// We start the range of binary search from largest weight in weights or
	// maxWeight and set the ending of the range to the sum of the elements of
	// weights, say totalWright. We have 2 variables, l = maxWeight and r =
	// totalWeight. Once can notice that the end of the range r is always a way to
	// ship the eleements within the required days (1). We find the mid of the range
	// via (l+r)/2 and check if using mid capacity can ship all the packages within
	// given days. If we're able to ship the packages with mid capacity within the
	// required days, we know that the answer is at most mid, so we can look for
	// even better answer by looking at the lower half, so r = mid - 1. Otherwise,
	// if we're unable to ship the packages with mid capacity, we cannot ship the
	// packages with any capacity <= mid. So, we move to the upper half of the range
	// by moving l = mid + 1.
	// To check if we can ship all packages with capacity c, we use a method
	// getShippingDays with given capacity and weights. We use days to track the
	// number of days required and currentLoad which is the running sum of the
	// weights. Here, days store the total number of days needed to ship all the
	// weights with c ship capacity and currentLoad tracks how much weigth has been
	// placed in the ship on a day. We iterate over weights and for each weight, we
	// place it in the ship and increase the ship's load to currentLoad += weight.
	// We keep on placing the weights until currentLoad > c. If currentLoad exceeds
	// capacity, we cannot keep adding weight and need an additional day. So, we
	// increase the days needed to ship the packages by 1, or days += 1 and also set
	// currentLoad = weight as this is the current load for the next day. At the
	// end, we return the days for given capacity = mid and compare with actual
	// given days. If it's > days, we increase l = mid+1, else we keep r = mid-1.
	// Time complexity - O(n*log500n) = O(nlogn), we first iterate through weights
	// to find maxLoad and totalLoad. In binary search we divide our range by half
	// every time. So for range R, we have O(logR) operatins. The range here is from
	// maxLoad to totalLoad. As per constraints, in worst case we iterate over (500,
	// 500n). So, the size of range = (n-1)*500 which requires O(log500n - 500) =
	// O(logn) for binary search. To see if we can deliver the packages in the
	// required number of days with specific capacity, we iterate through weights
	// array to see if the current capacity allows one to carry all the packages in
	// the given days, which needs O(n) time. So, we do binary search O(logn) time
	// and each one need further O(n) time, hence O(nlogn) time.
	// Space complexity - O(1)
	public static int shipWithinDays(int[] weights, int days) {
		int sum = 0;
		int maxWeight = 0;

		for (int weight : weights) {
			sum += weight;
			maxWeight = Math.max(maxWeight, weight);
		}

		int start = Math.max(maxWeight, sum / days);
		int end = sum;

		while (start <= end) {
			int mid = start + ((end - start) >> 1);

			if (getShippingDays(mid, weights) > days) {
				start = mid + 1;
			} else {
				end = mid - 1;
			}
		}
		return start;
	}

	// We find the number days needed to ship all the packacges with the given
	// capacity = mid.
	private static int getShippingDays(int capacity, int[] weights) {
		int n = weights.length;
		int days = 0;

		int curr = 0;

		for (int i = 0; i < n; i++) {
			curr += weights[i];

			if (curr > capacity) {
				days++;
				curr = weights[i];
			}
		}

		if (curr > 0) {
			days++;
		}

		return days;
	}

}
