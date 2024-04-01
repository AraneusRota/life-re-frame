(ns hello-re-frame.views
  (:require
    [re-frame.core :as re-frame]
    [re-com.core :as re-com :refer [at]]
    [re-pressed.core :as rp]
    [hello-re-frame.events :as events]
    [hello-re-frame.styles :as styles]
    [hello-re-frame.subs :as subs]
    [thi.ng.geom.rect :as rect]
    [thi.ng.geom.svg.core :as s]
    [thi.ng.geom.svg.adapter :as sa]
    [thi.ng.geom.gl.webgl.animator]))


;(defn dispatch-keydown-rules []
;  (re-frame/dispatch
;    [::rp/set-keydown-rules
;     {:event-keys [[[::events/set-re-pressed-example "Hello, world!"]
;                    [{:keyCode 72}                          ;; h
;                     {:keyCode 69}                          ;; e
;                     {:keyCode 76}                          ;; l
;                     {:keyCode 76}                          ;; l
;                     {:keyCode 79}]]]                       ;; o
;
;
;      :clear-keys
;      [[{:keyCode 27}]]}]))                                 ;; escape

(defn dispatch-keydown-rules []
  (re-frame/dispatch
    [::rp/set-keydown-rules
     {:event-keys [[[::events/tick]
                    [{:keyCode 32}]]]}]))

(def running (atom false))
;(reset! running true)
;(comment (js/setInterval #(re-frame/dispatch [::events/tick]) 80))

(defn display-re-pressed-example []
  (let [re-pressed-example (re-frame/subscribe [::subs/re-pressed-example])]
    [:div

     [:p
      "Re-pressed is listening for keydown events. However, re-pressed
      won't trigger any events until you set some keydown rules."]

     [:div
      [re-com/button
       :src (at)
       :on-click (fn [] (do (js/setInterval #(re-frame/dispatch [::events/tick]) 16) (reset! running true) (dispatch-keydown-rules)))
       :label "set keydown rules"]]

     [:p
      [:span
       "After clicking the button, you will have defined a rule that
       will display a message when you type "]
      [:strong [:code "hello"]]
      [:span ". So go ahead, try it out!"]]

     (when-let [rpe @re-pressed-example]
       [re-com/alert-box
        :src (at)
        :alert-type :info
        :body rpe])]))

(defn title []
  (let [name (re-frame/subscribe [::subs/name])]
    [re-com/title
     :src (at)
     :label (str "Hello from " @name)
     :level :level1
     :class (styles/level1)]))

(defn svg
  [attribs & body]
  [:svg
   (s/svg-attribs
     attribs
     {"xmlns"      "http://www.w3.org/2000/svg"
      "xmlnsXlink" "http://www.w3.org/1999/xlink"
      "version"    "1.1"})
   body])

(defn rectangle []
  (s/as-svg (rect/rect 300 2 300 400) {:fill "green" :key 0 :on-click (fn [] (re-frame/dispatch [:events/create]))}))

(defn cell [x y]
  (rect/rect x y 1 1))

;(defn cell->svg [[pos _] :as cell]
;  (s/as-svg cell {:fill "white" :key pos :on-click (fn [] (re-frame/dispatch [:events/create pos]))}))


(defn r2 []
  (s/as-svg (rect/rect 12 2 150 200) {:fill "red" :key 1}))

;(defn background []
;  (let [coords (for [x (range 100)
;                     y (range 100)]
;                 [x y])
;        on-click (fn [p] (fn [] (re-frame/dispatch [::events/create p])))
;        to-rect (fn [p] (s/rect (vec (map #(* % 10) p)) 10 10 {:key p :on-click (on-click p)}))]
;    (vec (map to-rect coords))))

(defn background []
  (let [coords (for [x (range 100)
                     y (range 100)]
                 [x y])
        on-click (fn [p] (fn [] (re-frame/dispatch [::events/create p])))
        to-rect (fn [p] (s/rect (vec (map #(* % 10) p)) 10 10 {:key p :on-click (on-click p)}))]
    (into [:<>] (vec (map to-rect coords)))))



(defn cells []
  (let [alive-cells (re-frame/subscribe [::subs/alive])
        to-rect (fn [p] (s/rect (vec (map #(* % 10) p)) 10 10 {:key (str "c" p) :fill "white"}))]
    (into [:<>] (vec (map to-rect @alive-cells)))))


;(defn main-panel []
;  [:div
;   (apply
;     svg
;     {:width 1000 :height 1000}
;     (vec (concat
;            (background)
;            (cells)
;            [(rectangle)
;             (r2)])))
;   [display-re-pressed-example]])

(defn b []
  [:svg
   {:width 1000 :height 1000}
   [background]
   [cells]])


(defn main-panel []
  [:div [b] [display-re-pressed-example]])

















;(comment [re-com/v-box
;          :src (at)
;          :height "100%"
;          :children [[title]
;                     [display-re-pressed-example]
;                     (svg nil (rectangle))]]))



