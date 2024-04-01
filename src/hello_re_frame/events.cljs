(ns hello-re-frame.events
  (:require
    [re-frame.core :as re-frame]
    [re-pressed.core :as rp]
    [hello-re-frame.db :as db]
    [day8.re-frame.tracing :refer-macros [fn-traced]]))


(re-frame/reg-event-db
  ::initialize-db
  (fn-traced [_ _] db/default-db))

(re-frame/reg-event-db
  ::set-re-pressed-example
  (fn [db [_ value]]
    (assoc db :re-pressed-example value)))

(def last-tick (atom (.getTime (js/Date.))))

(re-frame/reg-event-db
  ::tick
  (fn [db _]
    (if
      (let [last @last-tick
            now (reset! last-tick (.getTime (js/Date.)))
            diff (- now last)
            _ (print diff)]
        (>= diff 0))
      (let [neighbour-coords (fn [[x y]]
                               (for [dx (range -1 2)
                                     dy (range -1 2)
                                     :when (not (and (zero? dx) (zero? dy)))]
                                 [(+ x dx) (+ y dy)]))
            alive-cells (:alive-cells db)
            neighbour-coords-of-cells-incl-duplicates (mapcat neighbour-coords alive-cells)
            number-neighbours (->> neighbour-coords-of-cells-incl-duplicates
                                   (group-by identity)
                                   (mapcat (fn [[cell occurrences]] [cell (count occurrences)]))
                                   (apply hash-map))
            born-and-survivors-with-three-neighbours (map first (filter (fn [[_ n]] (= n 3)) number-neighbours))
            survivors-with-two-neighbours (filter #(= 2 (get number-neighbours %)) alive-cells)
            new-alive-cells (set (concat born-and-survivors-with-three-neighbours survivors-with-two-neighbours))]
        (assoc db :alive-cells new-alive-cells))
      db)))

(re-frame/reg-event-db
  ::create
  (fn [db [_ p]]
    (update-in db [:alive-cells] #(conj % p))))