package sam.model

import scalafx.beans.property.{DoubleProperty, ObjectProperty, StringProperty}

class Food (_name: String, _price: Double):
  val name: StringProperty = StringProperty(_name)
  val price: ObjectProperty[Double] = ObjectProperty[Double](_price)
  