package com.example.autoclicker.Commons.Domain.Utils

 sealed class Screens (val route : String){
  object  splash : Screens(route = "home_screen")
  object  home : Screens(route = "splash_screen")
  object  setting : Screens(route = "setting_screen")
  object  template : Screens(route = "template_screen")
  object  test : Screens(route = "test_screen")
  object  tutorial : Screens(route = "tutorial_screen")
}